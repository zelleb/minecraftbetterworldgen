//#if MC >= 26.3
//$$ package com.dafifi.betterworldgen.mixin;

//$$ import com.dafifi.betterworldgen.WorldgenRuntime;
//#if LOADER == fabric
//$$ import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
//$$ import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
//#else
//$$ import java.util.Map;
//$$ import java.util.function.Function;
//$$ import org.spongepowered.asm.mixin.injection.Redirect;
//#endif
//$$ import net.minecraft.world.level.levelgen.densityfunction.DensityFunctionCompiler;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//$$ /**
 //$$ * Minecraft 26.3+: density functions are compiled lazily, on whichever thread first asks for them, and compiled pieces
 //$$ * are cached and shared. Each compiler belongs to one world (or one Create World preview), so it remembers that world's
 //$$ * settings when it is created and installs them while it compiles. Otherwise a compile triggered from a thread that sees
 //$$ * other settings would bake those into the cache, and the preview would stop matching the generated world.
 //$$ */
//$$ @Mixin(DensityFunctionCompiler.class)
//$$ public abstract class DensityCompilerStateMixin {
    //$$ @Unique
    //$$ private WorldgenRuntime.State betterworldgen$state;

    //$$ @Inject(method = "<init>", at = @At("TAIL"))
    //$$ private void betterworldgen$captureState(CallbackInfo ci) {
        //$$ this.betterworldgen$state = WorldgenRuntime.active();
    //$$ }

    //#if LOADER == fabric
    //$$ // The compiler callback runs on cache misses in both vanilla and C2ME's replacement getSampler.
    //$$ @WrapMethod(method = "optimizeAndCompile")
    //$$ private DensitySampler betterworldgen$compileWithOwnSettings(DensityFunction function, Operation<DensitySampler> original) {
        //$$ WorldgenRuntime.State previous = WorldgenRuntime.threadOverride();
        //$$ WorldgenRuntime.setThreadOverride(this.betterworldgen$state);
        //$$ try {
            //$$ return original.call(function);
        //$$ } finally {
            //$$ WorldgenRuntime.setThreadOverride(previous);
        //$$ }
    //$$ }
    //#else
    //$$ @Redirect(method = "getSampler", at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"))
    //$$ private Object betterworldgen$compileWithOwnSettings(Map<Object, Object> samplers, Object function, Function<Object, Object> compile) {
        //$$ Object cached = samplers.get(function);
        //$$ if (cached != null) return cached;
        //$$ WorldgenRuntime.State previous = WorldgenRuntime.threadOverride();
        //$$ WorldgenRuntime.setThreadOverride(this.betterworldgen$state);
        //$$ try {
            //$$ return samplers.computeIfAbsent(function, compile);
        //$$ } finally {
            //$$ WorldgenRuntime.setThreadOverride(previous);
        //$$ }
    //$$ }
    //#endif
//$$ }
//#endif
