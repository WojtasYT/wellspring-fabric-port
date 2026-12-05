package net.mcreator.wellspring.souls;

import net.mcreator.wellspring.block.BlockofsoulsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.WeakHashMap;

/**
 * Logika Block of Souls - wszystko po stronie serwera (efekty wizualne klienta
 * sa w animateTick blokow).
 *
 * ETAP A (start):      zdarzeniowo - soul sand -> ichor_soaked_soul_sand
 * ETAP B (kapanie):    IchorSoakedSoulSandBlock.animateTick (klient)
 * ETAP C (przemiana):  IchorSoakedSoulSandBlock.randomTick  (serwer, 45/256)
 * Wlasciwosc A/B/C:    orbita + lewitacja + brak despawnu przedmiotow
 * Wlasciwosc D:        tarcza 10x10 - zero obrazen, zero knockbacku, laduje blok
 *
 * Nie ma zadnego globalnego skanowania swiata co tick: wszystko jest lokalne
 * (najblizsze sasiedztwo zdarzenia) albo cache'owane slabymi referencjami.
 */
@EventBusSubscriber(modid = "wellspring")
public class SoulsEvents {

	// ==================== KONFIGURACJA (pokrętła) ====================

	/**
	 * true = konstrukcja dziala TYLKO w Sifcie.
	 * false = dziala w kazdym wymiarze (Overworld, Nether, Sift, wymiary z modow).
	 *
	 * v1.5.2: false - na prosbe o dzialajacy Block of Souls w Overworldzie do trailera.
	 * Przelacznik obejmuje CALA funkcje bloku, bo wszystko przechodzi przez allowed():
	 *   - przemiana soul_sand -> ichor_soaked_soul_sand (tryStartAround)
	 *   - kocioł z ichorem i nacieki (onRightClickBlock)
	 *   - tarcza: brak obrazen i brak knockbacka (onLivingDamage, onLivingKnockBack)
	 *   - dusze lecace od gracza do bloku
	 *   - przyciazanie i orbita przedmiotow (onEntityTick)
	 *   - przedluzanie zycia przedmiotow (onItemExpire)
	 * Detonacja jest wyzwalana z przeładowania bloku, wiec tez dziala wszedzie.
	 *
	 * NIE dotyka czasteczek Siftu - te maja wlasny przelacznik (SiftMotes.REQUIRE_SIFT)
	 * i dalej sa tylko w Sifcie.
	 */
	public static final boolean REQUIRE_SIFT_DIMENSION = false;

	/** Identyfikator wymiaru z logu: "Level dimension: wellspring:thesift". */
	public static final ResourceKey<Level> SIFT = ResourceKey.create(Registries.DIMENSION,
			Identifier.fromNamespaceAndPath("wellspring", "thesift"));

	/** 45/256 = 0.17578125 - dokladnie tyle samo co vanilla mud -> clay. */
	public static final float CONVERSION_CHANCE = 45.0F / 256.0F;

	/** Maksymalna dlugosc prześwitu miedzy naciekiem a soul sand (vanilla: 11). */
	public static final int MAX_GAP = 11;

	// --- wlasciwosc D: tarcza ---
	public static final int WARD_RADIUS = 5; // 10x10 kratek w poziomie
	public static final int WARD_HEIGHT = 3; // +/- 3 w pionie
	public static final boolean PROTECT_ONLY_PLAYERS = true;
	/**
	 * Ile poziomu ladowania daje 1 punkt obrazen.
	 * Bylo 0.5 (cios zombie 3 dmg = +2, czyli 4 ciosy do pelna) - za szybko.
	 * Teraz 0.35: cios zombie 3 dmg = +1, czyli 16 ciosow do pelna.
	 */
	public static final float DAMAGE_TO_CHARGE = 0.35F;

	// --- wlasciwosci A/B/C: przedmioty ---
	public static final int ATTRACT_RADIUS = 6;
	public static final int ATTRACT_HEIGHT = 4;
	public static final int ITEM_EXTRA_LIFE_TICKS = 6000; // +5 minut przy probie despawnu

	/** Promien bazowy orbity. */
	public static final double ORBIT_RADIUS = 2.00D;
	/** Rozrzut promieni - zeby przedmioty nie lecialy jednym pierscieniem. */
	public static final double ORBIT_RADIUS_SPREAD = 0.85D;
	/** Bazowa wysokosc lewitacji nad blokiem. */
	public static final double ATTRACT_HOVER_HEIGHT = 1.15D;
	/** Rozrzut wysokosci - kazdy przedmiot krazy na INNEJ wysokosci. */
	public static final double HOVER_SPREAD = 0.95D;
	/**
	 * Bazowa predkosc styczna orbity (bloki/tick).
	 *
	 * NIE PODNOS tego bez powodu. Serwer wysyla klientowi predkosc bytu CO 10 TICKOW
	 * (ServerEntity.sendChanges -> tickCount % 10, sprawdzone bytecode'em), a miedzy
	 * wysylkami klient jedzie po prostej, nie po luku. Skok przy kazdej synchronizacji
	 * to r * (1 - cos(v*10/r)), czyli rosnie z KWADRATEM predkosci:
	 *   v=0.045, r=1.75 -> ~11 cm   (to bylo widac jako "zaciecie" co 0,5 s)
	 *   v=0.032, r=2.00 -> ~2,5 cm
	 *   v=0.020, r=2.00 -> ~1,0 cm  (plynnie, ale obrot trwa ~31 s)
	 */
	public static final double ORBIT_SPEED = 0.032D;
	/** Lagodniejsze dochodzenie do zadanej predkosci = mniej gwaltownych korekt. */
	public static final double ORBIT_LERP = 0.18D;
	/** Gdy w poblizu nie ma bloku dusz, ponowny skan dopiero po tylu tickach. */
	public static final int RESCAN_COOLDOWN_TICKS = 40;

	/** Cache: przedmiot -> stan orbity. Slabe referencje = nie wycieka pamiec. */
	private static final WeakHashMap<ItemEntity, Orbit> ORBITS = new WeakHashMap<>();

	private static final class Orbit {
		BlockPos target;
		int nextScan;
	}

	// ==================== STRUKTURA KONSTRUKCJI ====================

	/**
	 * Wynik rozpoznania konstrukcji: kociol z ichorem + czubek nacieku.
	 *
	 * UWAGA: celowo NIE uzywamy tu CauldronFluidContent. Rejestracja kotla w
	 * RegisterCauldronFluidContentEvent sprawiala, ze NeoForge podpowiadalo
	 * waniliowemu naciekowi "nad toba jest plyn" i PointedDripstoneBlock sam
	 * generowal krople WODY (bo vanilla mapuje kazdy plyn nie-lawa na wode).
	 * Rozpoznajemy kociol po prostu po tym, ze to nasz blok.
	 */
	public record IchorDrip(BlockPos cauldron, BlockPos tip) {

		public int currentLevel(Level level) {
			BlockState state = level.getBlockState(cauldron);
			return state.hasProperty(LayeredCauldronBlock.LEVEL)
					? state.getValue(LayeredCauldronBlock.LEVEL).intValue() : 0;
		}

		/** Zdejmuje dokladnie JEDEN poziom ichoru (albo oproznia kociol). */
		public void consumeOneLevel(Level level) {
			BlockState state = level.getBlockState(cauldron);
			if (!state.hasProperty(LayeredCauldronBlock.LEVEL)) {
				return;
			}
			int lv = state.getValue(LayeredCauldronBlock.LEVEL).intValue();
			if (lv <= 1) {
				level.setBlockAndUpdate(cauldron, Blocks.CAULDRON.defaultBlockState());
			} else {
				level.setBlockAndUpdate(cauldron,
						state.setValue(LayeredCauldronBlock.LEVEL, Integer.valueOf(lv - 1)));
			}
		}
	}

	/**
	 * Szuka kompletnej konstrukcji nad podanym blokiem (ktory ma byc soul sand
	 * albo juz ichor_soaked_soul_sand). Od dolu:
	 * prześwit 1..MAX_GAP -> pointed_dripstone (TIP_DIRECTION = DOWN)
	 * -> dripstone_block -> kociol z ichorem.
	 */
	public static IchorDrip find(Level level, BlockPos soulSand) {
		BlockPos pos = soulSand.above();
		int gap = 0;
		while (gap <= MAX_GAP && level.getBlockState(pos).isAir()) {
			pos = pos.above();
			gap++;
		}
		if (gap == 0 || gap > MAX_GAP) {
			return null;
		}
		BlockState tipState = level.getBlockState(pos);
		if (!tipState.is(Blocks.POINTED_DRIPSTONE)) {
			return null;
		}
		if (tipState.getValue(PointedDripstoneBlock.TIP_DIRECTION) != Direction.DOWN) {
			return null;
		}
		if (!level.getBlockState(pos.above()).is(Blocks.DRIPSTONE_BLOCK)) {
			return null;
		}
		BlockPos cauldron = pos.above(2);
		BlockState cauldronState = level.getBlockState(cauldron);
		if (WellspringSouls.ICHOR_CAULDRON == null || !cauldronState.is(WellspringSouls.ICHOR_CAULDRON)) {
			return null;
		}
		if (cauldronState.getValue(LayeredCauldronBlock.LEVEL).intValue() <= 0) {
			return null;
		}
		return new IchorDrip(cauldron, pos);
	}

	public static boolean allowed(Level level) {
		return !REQUIRE_SIFT_DIMENSION || SIFT.equals(level.dimension());
	}

	// ==================== ETAP A: START ====================

	/**
	 * Ostatnia czynność kompletująca konstrukcję jest zawsze położeniem bloku
	 * albo interakcją - oba przypadki są tu obsłużone. Dzięki temu nie trzeba
	 * skanować świata ani dodawać ticków waniliowemu soul sandowi.
	 */
	private static void tryStartAround(Level level, BlockPos origin) {
		if (level.isClientSide() || !allowed(level)) {
			return;
		}
		if (WellspringSouls.ICHOR_SOAKED_SOUL_SAND == null) {
			return;
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = -4; dy <= 4; dy++) {
					BlockPos target = origin.offset(dx, dy, dz);
					if (!level.getBlockState(target).is(Blocks.SOUL_SAND)) {
						continue;
					}
					if (find(level, target) == null) {
						continue;
					}
					level.setBlockAndUpdate(target, WellspringSouls.ICHOR_SOAKED_SOUL_SAND.defaultBlockState());
				}
			}
		}
	}

	@SubscribeEvent
	public static void onPlace(BlockEvent.EntityPlaceEvent event) {
		if (event.getLevel() instanceof Level level) {
			tryStartAround(level, event.getPos());
		}
	}

	@SubscribeEvent
	public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
		if (event.getLevel() instanceof Level level) {
			tryStartAround(level, event.getPos());
		}
	}

	// ==================== KOCIOŁ: NALEWANIE ICHORU ====================

	/**
	 * Nalewanie ichoru do ZWYKLEGO waniliowego kotla wiadrem.
	 *
	 * !!! DWA BLEDY, KTORE TU BYLY (i powodowaly rozlewanie sie ichoru): !!!
	 *
	 * 1) Handler wychodzil od razu na kliencie (level.isClientSide()).
	 *    RightClickBlock leci OBUSTRONNIE - klient tez go dostaje. Gdy anulowalismy
	 *    tylko na serwerze, klient i tak odpalal BucketItem.use i stawial u siebie
	 *    zrodlo ichoru nad kotlem. Efekt: "duch" plynu, ktory znika dopiero przy
	 *    aktualizacji bloku. => swiat zmieniamy TYLKO na serwerze, ANULUJEMY ZAWSZE.
	 *
	 * 2) Samo setCanceled(true) nie wystarcza. Domyslny cancellationResult to
	 *    InteractionResult.PASS (sprawdzone bytecode'em konstruktora RightClickBlock),
	 *    a PASS mowi grze "sprobuj uzyc przedmiotu" => BucketItem.use i tak sie
	 *    odpala. Musi byc SUCCESS.
	 */
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Level level = event.getLevel();
		if (!allowed(level)) {
			return;
		}
		if (WellspringSouls.ICHOR_CAULDRON == null || !WellspringSouls.ichorRegistered()) {
			return;
		}
		ItemStack held = event.getItemStack();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		Player player = event.getEntity();
		InteractionHand hand = event.getHand();
		Fluid ichor = WellspringSouls.ichor();

		boolean handled = false;

		if (held.getItem() instanceof BucketItem bucket && bucket.getContent() == ichor) {
			if (state.is(Blocks.CAULDRON)) {
				if (!level.isClientSide()) {
					level.setBlockAndUpdate(pos, WellspringSouls.ICHOR_CAULDRON.defaultBlockState()
							.setValue(LayeredCauldronBlock.LEVEL, Integer.valueOf(3)));
					swapHeld(player, hand, held, new ItemStack(Items.BUCKET));
					level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
							SoundSource.BLOCKS, 1.0F, 1.0F);
				}
				handled = true;
			} else if (state.is(WellspringSouls.ICHOR_CAULDRON)
					&& state.getValue(LayeredCauldronBlock.LEVEL).intValue() < 3) {
				if (!level.isClientSide()) {
					int current = state.getValue(LayeredCauldronBlock.LEVEL).intValue();
					level.setBlockAndUpdate(pos,
							state.setValue(LayeredCauldronBlock.LEVEL, Integer.valueOf(current + 1)));
					swapHeld(player, hand, held, new ItemStack(Items.BUCKET));
					level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
							SoundSource.BLOCKS, 1.0F, 1.0F);
				}
				handled = true;
			}
		} else if (held.getItem() == Items.BUCKET && state.is(WellspringSouls.ICHOR_CAULDRON)
				&& state.getValue(LayeredCauldronBlock.LEVEL).intValue() == 3) {
			if (!level.isClientSide()) {
				level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
				swapHeld(player, hand, held, new ItemStack(ichor.getBucket()));
				level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
						SoundSource.BLOCKS, 1.0F, 0.8F);
			}
			handled = true;
		}

		if (handled) {
			// SUCCESS, nie PASS - inaczej gra i tak odpali BucketItem.use i rozleje ichor.
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setUseBlock(TriState.FALSE);
			event.setUseItem(TriState.FALSE);
			event.setCanceled(true);
		}
	}

	private static void swapHeld(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
		if (player.isCreative()) {
			return;
		}
		held.shrink(1);
		if (held.isEmpty()) {
			player.setItemInHand(hand, result);
		} else if (!player.getInventory().add(result)) {
			player.drop(result, false);
		}
	}

	// ==================== WLASCIWOSC D: TARCZA ====================

	/**
	 * Gracz w obrebie 10x10 kratek nie dostaje obrazen - blok dusz laduje sie nimi.
	 * Od gracza do bloku leca dusze (to wlasnie mowi graczowi, CO go chroni).
	 * Po przekroczeniu maksimum - efektowna detonacja BEZ niszczenia terenu.
	 */
	@SubscribeEvent
	public static void onLivingDamage(LivingDamageEvent.Pre event) {
		LivingEntity entity = event.getEntity();
		if (PROTECT_ONLY_PLAYERS && !(entity instanceof Player)) {
			return;
		}
		if (!(entity.level() instanceof ServerLevel level) || !allowed(level)) {
			return;
		}
		if (WellspringSouls.blockOfSouls() == null) {
			return;
		}
		DamageContainer container = event.getContainer();
		float damage = container.getNewDamage();
		if (damage <= 0.0F) {
			return;
		}
		BlockPos ward = findNearestSouls(level, entity.blockPosition(), WARD_RADIUS, WARD_HEIGHT);
		if (ward == null) {
			return;
		}
		BlockState state = level.getBlockState(ward);
		if (!(state.getBlock() instanceof BlockofsoulsBlock)) {
			return; // blok nie ma naszej wlasciwosci CHARGE - nie ruszamy
		}
		int charge = state.getValue(BlockofsoulsBlock.CHARGE).intValue();

		// --- obrazenia przejete przez blok ---
		container.setNewDamage(0.0F);

		// --- dusze leca od gracza do bloku: to jest komunikat "ten blok Cie chroni" ---
		soulStream(level, entity, ward);
		level.sendParticles(ParticleTypes.SCULK_SOUL, ward.getX() + 0.5D, ward.getY() + 1.05D, ward.getZ() + 0.5D,
				14, 0.35D, 0.35D, 0.35D, 0.01D);
		level.playSound(null, ward, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 0.65F,
				1.05F + Math.min(0.45F, charge * 0.03F));

		int add = Math.max(1, Math.round(damage * DAMAGE_TO_CHARGE));
		int next = charge + add;
		if (next >= BlockofsoulsBlock.MAX_CHARGE) {
			level.setBlockAndUpdate(ward, Blocks.SOUL_SAND.defaultBlockState());
			detonate(level, ward);
		} else {
			level.setBlockAndUpdate(ward, state.setValue(BlockofsoulsBlock.CHARGE, Integer.valueOf(next)));
		}
	}

	/**
	 * Tarcza kasuje tez ODRZUT - inaczej gracz i tak odlatuje przy kazdym ciosie,
	 * co wyglada jakby blok nie dzialal. Zdarzenie jest ICancellableEvent,
	 * wiec samo setCanceled(true) wystarcza.
	 */
	@SubscribeEvent
	public static void onLivingKnockBack(LivingKnockBackEvent event) {
		LivingEntity entity = event.getEntity();
		if (PROTECT_ONLY_PLAYERS && !(entity instanceof Player)) {
			return;
		}
		Level level = entity.level();
		if (!allowed(level) || WellspringSouls.blockOfSouls() == null) {
			return;
		}
		if (findNearestSouls(level, entity.blockPosition(), WARD_RADIUS, WARD_HEIGHT) == null) {
			return;
		}
		event.setCanceled(true);
	}

	/**
	 * Strumien dusz od ofiary do bloku, po lekkim luku w gore.
	 * Rozlozenie wzdluz linii daje wrazenie przeplywu, a nie jednego wybuchu.
	 */
	private static void soulStream(ServerLevel level, LivingEntity from, BlockPos to) {
		Vec3 start = from.position().add(0.0D, from.getBbHeight() * 0.65D, 0.0D);
		Vec3 end = Vec3.atCenterOf(to);
		int steps = 14;
		for (int i = 1; i <= steps; i++) {
			double t = i / (double) steps;
			double arc = Math.sin(Math.PI * t) * 0.5D;
			double x = start.x + (end.x - start.x) * t;
			double y = start.y + (end.y - start.y) * t + arc;
			double z = start.z + (end.z - start.z) * t;
			level.sendParticles(ParticleTypes.SOUL, x, y, z, 2, 0.05D, 0.05D, 0.05D, 0.0D);
		}
		level.sendParticles(ParticleTypes.SOUL, start.x, start.y, start.z, 8, 0.2D, 0.2D, 0.2D, 0.01D);
	}

	/**
	 * Przeladowanie: efektowna detonacja, ale SWIADOMIE bez level.explode().
	 * explode() niszczy teren i obraza byty - a ten blok stoi w bazach graczy
	 * i ma byc tarcza, nie pulapka. Robimy wiec wlasnie:
	 *   - EXPLOSION_EMITTER (duzy wizualny wybuch) + chmary dusz i ichoru
	 *   - trzy warstwy dzwieku
	 *   - impuls odrzucajacy byty (graczy NIE)
	 */
	private static void detonate(ServerLevel level, BlockPos ward) {
		Vec3 c = Vec3.atCenterOf(ward);
		level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		level.sendParticles(ParticleTypes.SCULK_SOUL, c.x, c.y + 0.2D, c.z, 90, 1.4D, 1.0D, 1.4D, 0.06D);
		level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 0.5D, c.z, 70, 1.8D, 1.4D, 1.8D, 0.03D);
		if (WellspringSouls.ICHOR_DRIP != null) {
			level.sendParticles(WellspringSouls.ICHOR_DRIP, c.x, c.y, c.z, 50, 1.0D, 0.9D, 1.0D, 0.15D);
		}
		level.playSound(null, ward, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 1.3F, 1.15F);
		level.playSound(null, ward, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 1.8F, 0.5F);
		level.playSound(null, ward, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 1.1F, 0.65F);

		AABB area = new AABB(ward).inflate(5.0D);
		for (Entity e : level.getEntitiesOfClass(Entity.class, area)) {
			if (e instanceof Player) {
				continue; // tarcza nie krzywdzi graczy
			}
			Vec3 delta = e.position().subtract(c);
			double dist = Math.max(delta.length(), 0.7D);
			Vec3 push = delta.normalize().scale(Math.min(1.7D, 2.6D / dist)).add(0.0D, 0.35D, 0.0D);
			e.setDeltaMovement(e.getDeltaMovement().add(push));
		}
	}

	// ==================== WLASCIWOSCI A + B: ORBITA PRZEDMIOTOW ====================

	/**
	 * Wczesniejsza wersja DODAWALA skladowa styczna o stalej dlugosci 0.30 co tick
	 * przy tlumieniu 0.86 - czyli predkosc styczna rosla do ~2.1 bloku/tick
	 * i przedmioty byly wystrzeliwane, a potem spadaly. To byl ten "odrzut".
	 *
	 * Teraz predkosc jest ZADANA (nie kumulowana) i blok dochodzi do niej plynnie
	 * przez lerp:
	 *   - skladowa promieniowa = sprezyna do ORBIT_RADIUS (ciagnie z daleka,
	 *     odpycha gdy za blisko),
	 *   - skladowa styczna = stala predkosc obrotu, nieco wieksza przy bloku,
	 *   - skladowa pionowa = trzymanie na wysokosci lewitacji.
	 * Dzieki temu przedmioty ladnie kraza i wisza, dopoki gracz ich nie zabierze.
	 */
	@SubscribeEvent
	public static void onEntityTick(EntityTickEvent.Post event) {
		if (!(event.getEntity() instanceof ItemEntity item)) {
			return;
		}
		Level level = item.level();
		if (level.isClientSide() || !allowed(level)) {
			return;
		}
		if (WellspringSouls.blockOfSouls() == null) {
			return;
		}

		Orbit orbit = ORBITS.get(item);
		if (orbit == null) {
			orbit = new Orbit();
			ORBITS.put(item, orbit);
		}

		boolean valid = orbit.target != null && isSoulsBlock(level.getBlockState(orbit.target));
		if (!valid && item.tickCount >= orbit.nextScan) {
			orbit.target = findNearestSouls(level, item.blockPosition(), ATTRACT_RADIUS, ATTRACT_HEIGHT);
			// brak bloku w poblizu -> nie skanuj 1500 kratek co tick, poczekaj
			orbit.nextScan = item.tickCount + (orbit.target == null ? RESCAN_COOLDOWN_TICKS : 0);
		}
		if (orbit.target == null) {
			item.setNoGravity(false);
			return;
		}

		// Kazdy przedmiot ma WLASNY pierscien, wlasna wysokosc, wlasna predkosc
		// i wlasny kierunek obrotu. Wszystko wyznaczone deterministycznie z ID bytu,
		// wiec nie zmienia sie z ticka na tick (nie ma migotania) i nie wymaga pamieci.
		int h = mix(item.getId());
		double radius = ORBIT_RADIUS + (h % 1000) / 1000.0D * ORBIT_RADIUS_SPREAD;
		double hover = ATTRACT_HOVER_HEIGHT + ((h >>> 10) % 1000) / 1000.0D * HOVER_SPREAD;
		double speed = ORBIT_SPEED * (0.85D + ((h >>> 20) % 1000) / 1000.0D * 0.35D);
		double spin = ((h >>> 30) & 1) == 0 ? 1.0D : -1.0D;

		Vec3 center = Vec3.atCenterOf(orbit.target).add(0.0D, hover, 0.0D);
		Vec3 toCenter = center.subtract(item.position());
		double dist = toCenter.length();
		if (dist > ATTRACT_RADIUS + 2.0D) {
			ORBITS.remove(item);
			item.setNoGravity(false);
			return;
		}
		item.setNoGravity(true);
		if (dist < 1.0E-4D) {
			item.setDeltaMovement(Vec3.ZERO);
			return;
		}

		Vec3 dir = toCenter.scale(1.0D / dist); // jednostkowy wektor do srodka
		Vec3 tangent = new Vec3(-dir.z, 0.0D, dir.x).scale(spin); // poziomo, prostopadle

		double radial = clamp((dist - radius) * 0.045D, -0.04D, 0.10D);
		double tang = speed * Math.min(1.6D, (radius + 0.7D) / Math.max(dist, 0.5D));
		double vert = clamp((center.y - item.position().y) * 0.10D, -0.05D, 0.05D);

		Vec3 desired = dir.scale(radial).add(tangent.scale(tang)).add(0.0D, vert, 0.0D);
		item.setDeltaMovement(item.getDeltaMovement().lerp(desired, ORBIT_LERP));
	}

	/** C: przedmiot w polu bloku dusz nie despawnuje się. */
	@SubscribeEvent
	public static void onItemExpire(ItemExpireEvent event) {
		ItemEntity item = event.getEntity();
		Level level = item.level();
		if (level.isClientSide() || !allowed(level)) {
			return;
		}
		BlockPos target = null;
		Orbit orbit = ORBITS.get(item);
		if (orbit != null && orbit.target != null && isSoulsBlock(level.getBlockState(orbit.target))) {
			target = orbit.target;
		} else {
			target = findNearestSouls(level, item.blockPosition(), ATTRACT_RADIUS, ATTRACT_HEIGHT);
		}
		if (target != null) {
			event.setExtraLife(ITEM_EXTRA_LIFE_TICKS);
		}
	}

	// ==================== POMOCNICZE ====================

	/**
	 * Mieszanie ID bytu (rozpraszanie typu xxHash), zeby rozrzut parametrow orbity
	 * byl rowny nawet dla sasiadujacych ID i stabilny przez cale zycie przedmiotu.
	 */
	private static int mix(int x) {
		x ^= x >>> 16;
		x *= 0x7feb352d;
		x ^= x >>> 15;
		x *= 0x846ca68b;
		x ^= x >>> 16;
		return x & 0x7fffffff;
	}

	private static double clamp(double value, double low, double high) {
		return value < low ? low : (value > high ? high : value);
	}

	/** true tylko dla bloku dusz (dowolnego naladowania). */
	private static boolean isSoulsBlock(BlockState state) {
		Block souls = WellspringSouls.blockOfSouls();
		return souls != null && state.is(souls);
	}

	/**
	 * Najblizszy block_of_souls wokol punktu. Szuka PIERSCIENIAMI (Chebyshev)
	 * i konczy na pierwszym znalezionym - w typowym przypadku to ~70 odczytow
	 * bloku zamiast ~1500 przy pelnym skanie pudelka.
	 */
	private static BlockPos findNearestSouls(Level level, BlockPos origin, int radius, int height) {
		for (int r = 0; r <= radius; r++) {
			BlockPos best = null;
			double bestDist = Double.MAX_VALUE;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (r > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != r) {
						continue; // tylko obwod pierscienia
					}
					for (int dy = -height; dy <= height; dy++) {
						BlockPos candidate = origin.offset(dx, dy, dz);
						if (!isSoulsBlock(level.getBlockState(candidate))) {
							continue;
						}
						double dist = candidate.distSqr(origin);
						if (dist < bestDist) {
							bestDist = dist;
							best = candidate;
						}
					}
				}
			}
			if (best != null) {
				return best;
			}
		}
		return null;
	}

	/** Uzywane przez blok posredni, zeby nie zostawiac zablokowanego stanu. */
	public static Block soulsOrSoulSand(Level level, BlockPos pos) {
		return find(level, pos) != null ? WellspringSouls.ICHOR_SOAKED_SOUL_SAND : Blocks.SOUL_SAND;
	}
}
