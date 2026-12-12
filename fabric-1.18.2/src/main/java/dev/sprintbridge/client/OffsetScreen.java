package dev.sprintbridge.client;

import java.io.IOException;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

final class OffsetScreen extends Screen implements OffsetLayout.View {
    private final Screen parent;
    private final OffsetEditor editor = new OffsetEditor();
    private int x, y, w, step;
    OffsetScreen(Screen parent) { super(new LiteralText("Offsets")); this.parent=parent; }
    @Override protected void init() {
        w=Math.min(320,width-18); step=Math.min(22,(height-44)/9);
        x=(width-w)/2; y=(height-9*step)/2;
        OffsetLayout.build(editor,this,w);
    }
    @Override public void button(int dx,int row,int span,String label,OffsetLayout.Action action) {
        addDrawableChild(new ButtonWidget(x+dx,y+row*step,span,step-2,new LiteralText(textRenderer.trimToWidth(label,span-8)),b->{
            try { action.run(); } catch (IOException | SecurityException ex) { editor.status="Error: "+ex.getMessage(); }
            if (client.currentScreen==this) init(client,width,height);
        }));
    }
    @Override public void slider(int row,OffsetEditor.Knob axis) {
        addDrawableChild(new SliderWidget(x,y+row*step,w,step-2,new LiteralText(axis.label+"   "+axis.get()),(axis.get()-axis.min)/(double)(axis.max-axis.min)) {
            @Override protected void updateMessage() { setMessage(new LiteralText(axis.label+"   "+(axis.min+Math.round((axis.max-axis.min)*value)))); }
            @Override protected void applyValue() { axis.set(axis.min+(int)Math.round((axis.max-axis.min)*value)); }
            private void show(int level) {
                value=(level-axis.min)/(double)(axis.max-axis.min);
                applyValue();
                updateMessage();
            }
            @Override public boolean keyPressed(int code,int scancode,int modifiers) {
                int digit = code >= 48 && code <= 57 ? code - 48 : code >= 320 && code <= 329 ? code - 320 : -1;
                if(digit >= 0) { show(editor.typeDigit(axis,digit)); return true; }
                if(code==263 || code==262) { show(Compat.clamp(axis.get()+(code==262?1:-1),axis.min,axis.max)); return true; }
                return super.keyPressed(code,scancode,modifiers);
            }
        });
    }
    @Override public void render(MatrixStack m,int mx,int my,float dt) {
        MenuArt.panel(m,x-5,y-17,w+10,step*9+36);
        String title=editor.browsing?"Import - "+(editor.folder==null?"Drives":editor.folder):"Offsets - "+(editor.draft.center?"Center":"Side")+" - Click a slider to type";
        MenuArt.centered(m,textRenderer,textRenderer.trimToWidth(title,w),width/2,y-13,0xffffff);
        MenuArt.centered(m,textRenderer,textRenderer.trimToWidth(editor.status,w),width/2,y+9*step+3,0xdddddd);
        super.render(m,mx,my,dt);
    }
    @Override public void close() { onClose(); }
    @Override public void onClose() { client.setScreen(parent); }
}
