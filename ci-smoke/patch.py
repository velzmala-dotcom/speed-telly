import pathlib,sys
def sub(p,o,n):
    s=pathlib.Path(p).read_text(); assert o in s,(p,o); pathlib.Path(p).write_text(s.replace(o,n,1))
c='fabric-1.16.5/src/main/java/dev/sprintbridge/client/'
sub(c+'mixin/ClientTickMixin.java','CreditScreen.tick((MinecraftClient) (Object) this);','CreditScreen.tick((MinecraftClient) (Object) this);\n        dev.sprintbridge.client.Smoke.tick((MinecraftClient) (Object) this);')
pathlib.Path(c+'Smoke.java').write_text('''package dev.sprintbridge.client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
public final class Smoke {
    private static int ticks;
    public static void tick(MinecraftClient client) {
        if (client.overlay != null) return;
        ticks++;
        if (ticks == 40) {
            org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
            System.out.println("SMOKE audit ok");
        }
        Screen next = null;
        if (ticks == 60) next = new SpeedTellyScreen(null);
        if (ticks == 80) next = new PresetScreen(null);
        if (ticks == 100) next = new OffsetScreen(null);
        if (ticks == 120) next = new ContributorScreen(null);
        if (ticks == 140) next = new net.minecraft.client.gui.screen.option.ControlsOptionsScreen(null, client.options);
        if (next != null) { client.openScreen(next); System.out.println("SMOKE opened " + next.getClass().getSimpleName()); }
        if (ticks == 160) { System.out.println("SMOKE done credits=" + CreditArtwork.available()); client.scheduleStop(); }
    }
}
''')
c='forge-1.12.2/src/main/java/dev/sprintbridge/client/'
sub(c+'SpeedTellyForge.java','SprintBridge.init();','SprintBridge.init();\n        MinecraftForge.EVENT_BUS.register(new Smoke());')
pathlib.Path(c+'Smoke.java').write_text('''package dev.sprintbridge.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
public final class Smoke {
    private int ticks;
    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) throws Exception {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        ticks++;
        if (ticks == 40) {
            Class.forName("dev.sprintbridge.client.Legacy");
            Class.forName("dev.sprintbridge.client.BlockStackCycle");
            System.out.println("SMOKE reflection ok");
        }
        GuiScreen next = null;
        if (ticks == 60) next = new SpeedTellyScreen(null);
        if (ticks == 90) next = new OffsetScreen(null);
        if (ticks == 120) next = SpeedTellyScreen.notice();
        if (ticks == 150) next = new net.minecraft.client.gui.GuiControls(null, mc.gameSettings);
        if (next != null) { mc.displayGuiScreen(next); System.out.println("SMOKE opened " + next.getClass().getSimpleName()); }
        if (ticks == 180) { System.out.println("SMOKE done"); mc.shutdown(); }
    }
}
''')
sub('forge-1.12.2/build.gradle','    runDir = "run"\n','    runDir = "run"\n    clientJvmArgs = ["-Dfml.coreMods.load=dev.sprintbridge.client.input.HeldKeyPlugin"]\n')
