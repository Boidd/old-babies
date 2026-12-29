package io.github.boidd.oldBabies.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.util.Set;

//Restored RabbitModel class from previous game versions (revamped in 26.1)
public class ClassicRabbitModel extends EntityModel<RabbitRenderState> {

    private static final float REAR_JUMP_ANGLE = 50.0F;
    private static final float FRONT_JUMP_ANGLE = -40.0F;
    private static final float NEW_SCALE = 0.6F;

    private static final MeshTransformer ADULT_TRANSFORMER = MeshTransformer.scaling(NEW_SCALE);
    private static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(
            true, 22.0F, 2.0F, 2.65F, 2.5F, 36.0F, Set.of("head", "left_ear", "right_ear", "nose")
    );

    private static final String LEFT_HAUNCH = "left_haunch";
    private static final String RIGHT_HAUNCH = "right_haunch";
    private final ModelPart leftHaunch;
    private final ModelPart rightHaunch;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart head;

    public ClassicRabbitModel(final ModelPart root) {
        super(root);
        this.leftHaunch = root.getChild(LEFT_HAUNCH);
        this.rightHaunch = root.getChild(RIGHT_HAUNCH);
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer(final boolean baby, final boolean shrink) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition leftHaunch = root.addOrReplaceChild(
                LEFT_HAUNCH,
                CubeListBuilder.create().texOffs(30, 15).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(3.0F, 17.5F, 3.7F, -0.36651915F, 0.0F, 0.0F)
        );
        PartDefinition rightHaunch = root.addOrReplaceChild(
                RIGHT_HAUNCH,
                CubeListBuilder.create().texOffs(16, 15).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(-3.0F, 17.5F, 3.7F, -0.36651915F, 0.0F, 0.0F)
        );
        leftHaunch.addOrReplaceChild(
                "left_hind_foot", CubeListBuilder.create().texOffs(26, 24).addBox(-1.0F, 5.5F, -3.7F, 2.0F, 1.0F, 7.0F), PartPose.rotation(0.36651915F, 0.0F, 0.0F)
        );
        rightHaunch.addOrReplaceChild(
                "right_hind_foot", CubeListBuilder.create().texOffs(8, 24).addBox(-1.0F, 5.5F, -3.7F, 2.0F, 1.0F, 7.0F), PartPose.rotation(0.36651915F, 0.0F, 0.0F)
        );
        root.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -10.0F, 6.0F, 5.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 8.0F, (float) (-Math.PI / 9), 0.0F, 0.0F)
        );
        root.addOrReplaceChild(
                "left_front_leg",
                CubeListBuilder.create().texOffs(8, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(3.0F, 17.0F, -1.0F, -0.19198622F, 0.0F, 0.0F)
        );
        root.addOrReplaceChild(
                "right_front_leg",
                CubeListBuilder.create().texOffs(0, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(-3.0F, 17.0F, -1.0F, -0.19198622F, 0.0F, 0.0F)
        );
        PartDefinition head = root.addOrReplaceChild(
                "head", CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 16.0F, -1.0F)
        );
        head.addOrReplaceChild(
                "right_ear",
                CubeListBuilder.create().texOffs(52, 0).addBox(-2.5F, -9.0F, -1.0F, 2.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12), 0.0F)
        );
        head.addOrReplaceChild(
                "left_ear",
                CubeListBuilder.create().texOffs(58, 0).addBox(0.5F, -9.0F, -1.0F, 2.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12), 0.0F)
        );
        root.addOrReplaceChild(
                "tail",
                CubeListBuilder.create().texOffs(52, 6).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 20.0F, 7.0F, -0.3490659F, 0.0F, 0.0F)
        );
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(32, 9).addBox(-0.5F, -2.5F, -5.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);

        MeshTransformer adultTransformer = shrink ? ADULT_TRANSFORMER : MeshTransformer.IDENTITY;
        return LayerDefinition.create(mesh, 64, 32).apply(baby ? BABY_TRANSFORMER : adultTransformer);
    }

    public void setupAnim(final @NonNull RabbitRenderState state) {
        super.setupAnim(state);
        float degreeToRadConversion = (float) (Math.PI / 180.0);

        //head rot
        this.head.xRot = state.xRot * degreeToRadConversion;
        this.head.yRot = state.yRot * degreeToRadConversion;

        //jump rot
        float jumpRotation = Mth.sin(state.jumpCompletion * (float) Math.PI);
        this.leftHaunch.xRot += jumpRotation * REAR_JUMP_ANGLE * degreeToRadConversion;
        this.rightHaunch.xRot += jumpRotation * REAR_JUMP_ANGLE * degreeToRadConversion;
        this.leftFrontLeg.xRot += jumpRotation * FRONT_JUMP_ANGLE * degreeToRadConversion;
        this.rightFrontLeg.xRot += jumpRotation * FRONT_JUMP_ANGLE * degreeToRadConversion;
    }

}
