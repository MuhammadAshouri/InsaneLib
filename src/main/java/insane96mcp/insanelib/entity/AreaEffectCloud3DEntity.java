package insane96mcp.insanelib.entity;

import com.google.common.collect.Lists;
import insane96mcp.insanelib.setup.ILRegistries;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class AreaEffectCloud3DEntity extends AreaEffectCloud {
	public AreaEffectCloud3DEntity(EntityType<? extends AreaEffectCloud3DEntity> cloud, Level world) {
		super(cloud, world);
	}

	public AreaEffectCloud3DEntity(Level worldIn, double x, double y, double z) {
		this(ILRegistries.AREA_EFFECT_CLOUD_3D.get(), worldIn);
		this.setPos(x, y, z);
	}

	public AreaEffectCloud3DEntity(AreaEffectCloud areaEffectCloudEntity) {
		this(ILRegistries.AREA_EFFECT_CLOUD_3D.get(), areaEffectCloudEntity.level());
		this.setPos(areaEffectCloudEntity.getX(), areaEffectCloudEntity.getY(), areaEffectCloudEntity.getZ());
		CompoundTag nbt = new CompoundTag();
		areaEffectCloudEntity.saveAsPassenger(nbt);
		this.readAdditionalSaveData(nbt);
	}

	@Override
	public void refreshDimensions() {
		super.refreshDimensions();
		double radius = (double)this.getDimensions(Pose.STANDING).width() / 2.0D;
		this.setBoundingBox(new AABB(this.getX() - radius, this.getY() - radius, this.getZ() - radius, this.getX() + radius, this.getY() + radius, this.getZ() + radius));
	}

	@Override
	public void tick() {
		boolean isCurrentlyWaiting = this.isWaiting();
		float radius = this.getRadius();
		if (this.level().isClientSide) {
			if (isCurrentlyWaiting && this.random.nextBoolean()) {
				return;
			}

			ParticleOptions particleoptions = this.getParticle();
			int particleAmount;
			float particleRadius;
			if (isCurrentlyWaiting) {
				particleAmount = 2;
				particleRadius = 0.2F;
			} else {
				particleAmount = Mth.ceil((float) Math.PI * radius * radius);
				particleRadius = radius;
			}

			for (int j = 0; j < particleAmount; j++) {
				float x = Mth.nextFloat(this.random, -particleRadius, particleRadius);
				float y = Mth.nextFloat(this.random, -particleRadius, particleRadius);
				float z = Mth.nextFloat(this.random, -particleRadius, particleRadius);
				if ((x*x) + (y*y) + (z*z) > (particleRadius * particleRadius))
					continue;
				x += (float) this.getX();
				y += (float) this.getY();
				z += (float) this.getZ();
				if (particleoptions.getType() == ParticleTypes.ENTITY_EFFECT) {
					if (isCurrentlyWaiting && this.random.nextBoolean()) {
						this.level().addAlwaysVisibleParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1), x, y, z, 0.0, 0.0, 0.0);
					} else {
						this.level().addAlwaysVisibleParticle(particleoptions, x, y, z, 0.0, 0.0, 0.0);
					}
				} else if (isCurrentlyWaiting) {
					this.level().addAlwaysVisibleParticle(particleoptions, x, y, z, 0.0, 0.0, 0.0);
				} else {
					this.level()
							.addAlwaysVisibleParticle(
									particleoptions, x, y, z, (0.5 - this.random.nextDouble()) * 0.15, 0.01F, (0.5 - this.random.nextDouble()) * 0.15
							);
				}
			}
		}
		else {
			if (this.tickCount >= this.waitTime + this.duration) {
				this.discard();
				return;
			}

			boolean isWaiting = this.tickCount < this.waitTime;
			if (isCurrentlyWaiting != isWaiting) {
				this.setWaiting(isWaiting);
			}

			if (isWaiting) {
				return;
			}

			if (this.radiusPerTick != 0.0F) {
				radius += this.radiusPerTick;
				if (radius < 0.5F) {
					this.discard();
					return;
				}

				this.setRadius(radius);
			}

			if (this.tickCount % 5 == 0) {
				this.victims.entrySet().removeIf(p_287380_ -> this.tickCount >= p_287380_.getValue());
				if (!this.potionContents.hasEffects()) {
					this.victims.clear();
				} else {
					List<MobEffectInstance> list = Lists.newArrayList();
					if (this.potionContents.potion().isPresent()) {
						for (MobEffectInstance mobeffectinstance1 : this.potionContents.potion().get().value().getEffects()) {
							list.add(
									new MobEffectInstance(
											mobeffectinstance1.getEffect(),
											mobeffectinstance1.mapDuration(p_267926_ -> p_267926_ / 4),
											mobeffectinstance1.getAmplifier(),
											mobeffectinstance1.isAmbient(),
											mobeffectinstance1.isVisible()
									)
							);
						}
					}

					list.addAll(this.potionContents.customEffects());
					List<LivingEntity> list1 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
					if (!list1.isEmpty()) {
						for (LivingEntity livingentity : list1) {
							if (!this.victims.containsKey(livingentity) && livingentity.isAffectedByPotions()) {
								double x = livingentity.getX() - this.getX();
								double y = livingentity.getY() + (livingentity.getDimensions(livingentity.getPose()).height() / 2) - (this.getY());
								double z = livingentity.getZ() - this.getZ();
								double distanceSqr = x * x + y * y + z * z;
								if (distanceSqr <= (double)(radius * radius)) {
									this.victims.put(livingentity, this.tickCount + this.reapplicationDelay);

									for (MobEffectInstance mobeffectinstance : list) {
										if (mobeffectinstance.getEffect().value().isInstantenous()) {
											mobeffectinstance.getEffect()
													.value()
													.applyInstantenousEffect(this, this.getOwner(), livingentity, mobeffectinstance.getAmplifier(), 0.5);
										} else {
											livingentity.addEffect(new MobEffectInstance(mobeffectinstance), this);
										}
									}

									if (this.radiusOnUse != 0.0F) {
										radius += this.radiusOnUse;
										if (radius < 0.5F) {
											this.discard();
											return;
										}

										this.setRadius(radius);
									}

									if (this.durationOnUse != 0) {
										this.duration = this.duration + this.durationOnUse;
										if (this.duration <= 0) {
											this.discard();
											return;
										}
									}
								}
							}
						}
					}
				}
			}
		}
	}

	@Override
	public EntityDimensions getDimensions(Pose poseIn) {
		return EntityDimensions.scalable(this.getRadius() * 2.0F, this.getRadius() * 2.0F);
	}
}
