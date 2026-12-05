package net.mcreator.wellspring.entity.model;

import net.minecraft.resources.Identifier;

import net.mcreator.wellspring.entity.BluubVariants;
import net.mcreator.wellspring.entity.BluubEntity;

import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.cache.GeckoLibResources;

public class BluubModel extends DefaultedEntityGeoModel<BluubEntity> {

    public static final DataTicket<String> TEXTURE = DataTicket.create("wellspring_bluub_texture", String.class);

    /** Flat layout fallback when assets were imported without entity/ subfolders. */
    private static final Identifier MODEL_FLAT = Identifier.fromNamespaceAndPath("wellspring", "bluubsnowy");
    private static final Identifier ANIM_FLAT = Identifier.fromNamespaceAndPath("wellspring", "bluubsnowy");

    /** Wariant ichorowy: geckolib/models/[entity/]blub-ichor-wariant.geo.json, animacje: geckolib/animations/[entity/]blub-ichor-wariant.animation.json */
    private static final Identifier MODEL_ICHOR = Identifier.fromNamespaceAndPath("wellspring", "entity/blub-ichor-wariant");
    private static final Identifier MODEL_ICHOR_FLAT = Identifier.fromNamespaceAndPath("wellspring", "blub-ichor-wariant");

    public BluubModel() {
        // DefaultedEntityGeoModel prefixes model/anim keys with entity/
        // matching: geckolib/models/entity/<path> and geckolib/animations/entity/<path>
        super(Identifier.fromNamespaceAndPath("wellspring", "bluubsnowy"));
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        String texture = renderState.getOrDefaultGeckolibData(TEXTURE, BluubVariants.DEFAULT_TEXTURE);
        if (BluubVariants.ICHOR_TEXTURE.equals(texture)) {
            var models = GeckoLibResources.getBakedModels().cache();
            if (models.containsKey(MODEL_ICHOR))
                return MODEL_ICHOR;
            if (models.containsKey(MODEL_ICHOR_FLAT))
                return MODEL_ICHOR_FLAT;
        }
        Identifier preferred = super.getModelResource(renderState);
        if (GeckoLibResources.getBakedModels().cache().containsKey(preferred))
            return preferred;
        return MODEL_FLAT;
    }

    @Override
    public Identifier getAnimationResource(BluubEntity animatable) {
        if (BluubVariants.ICHOR_TEXTURE.equals(animatable.getTexture())) {
            var anims = GeckoLibResources.getBakedAnimations().cache();
            if (anims.containsKey(MODEL_ICHOR))
                return MODEL_ICHOR;
            if (anims.containsKey(MODEL_ICHOR_FLAT))
                return MODEL_ICHOR_FLAT;
            // brak osobnego pliku animacji wariantu -> animacje podstawowego bluba (nazwy animacji musza sie zgadzac z kosciami modelu)
        }
        Identifier preferred = super.getAnimationResource(animatable);
        if (GeckoLibResources.getBakedAnimations().cache().containsKey(preferred))
            return preferred;
        return ANIM_FLAT;
    }

    @Override
    public Identifier[] getAnimationResourceFallbacks(BluubEntity animatable) {
        return new Identifier[]{ANIM_FLAT};
    }

    /**
     * MCreator stores entity textures under textures/entities/ (plural),
     * not GeckoLib DefaultedEntityGeoModel's textures/entity/.
     */
    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        String texture = renderState.getOrDefaultGeckolibData(TEXTURE, BluubVariants.DEFAULT_TEXTURE);
        return Identifier.fromNamespaceAndPath("wellspring", "textures/entities/" + texture + ".png");
    }

    @Override
    public void addAdditionalStateData(BluubEntity animatable, Object relatedObject, GeoRenderState renderState) {
        renderState.addGeckolibData(TEXTURE, animatable.getTexture());
    }
}
