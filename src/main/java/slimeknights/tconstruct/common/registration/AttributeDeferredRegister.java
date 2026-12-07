package slimeknights.tconstruct.common.registration;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.registries.DeferredHolder;

/** @deprecated use {@link slimeknights.mantle.registration.deferred.AttributeDeferredRegister} */
@Deprecated(forRemoval = true)
public class AttributeDeferredRegister extends slimeknights.mantle.registration.deferred.AttributeDeferredRegister {
  public AttributeDeferredRegister(String modID) {
    super(modID);
  }

  /** Registers a percent attribute between 0 and 1. */
  @SuppressWarnings("unchecked")
  public DeferredHolder<Attribute, Attribute> registerPercent(String name, float defaultValue, boolean sync) {
    Builder builder = register(name);
    if (sync) {
      builder.sync();
    }
    return (DeferredHolder<Attribute, Attribute>) (Object) builder.percent(defaultValue);
  }

  /** Registers a multiplier attribute between 0 and 100, defaulting to 1. */
  @SuppressWarnings("unchecked")
  public DeferredHolder<Attribute, Attribute> registerMultiplier(String name, boolean sync) {
    Builder builder = register(name);
    if (sync) {
      builder.sync();
    }
    return (DeferredHolder<Attribute, Attribute>) (Object) builder.multiplier();
  }

  /** Registers a ranged attribute. */
  @SuppressWarnings("unchecked")
  public DeferredHolder<Attribute, Attribute> register(String name, double defaultValue, double min, double max, boolean sync) {
    Builder builder = register(name);
    if (sync) {
      builder.sync();
    }
    return (DeferredHolder<Attribute, Attribute>) (Object) builder.ranged((float) defaultValue, (float) min, (float) max);
  }

}

