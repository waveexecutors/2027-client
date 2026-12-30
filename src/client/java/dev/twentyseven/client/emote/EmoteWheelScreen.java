package dev.twentyseven.client.emote;

import dev.twentyseven.client.ui.ClientFont;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class EmoteWheelScreen extends Screen {
    private final Screen parent;
    private int panelX, panelY, panelW, panelH, gridX, gridY, cellW;
    private static final int COLS = 6;

    public EmoteWheelScreen(Screen parent) {
        super(Text.literal("2027 Emotes"));
        this.parent = parent;
    }
    @Override public boolean shouldPause() { return false; }

    @Override protected void init() {
        panelW = Math.min(690, width - 20); panelH = Math.min(430, height - 20);
        panelX = (width-panelW)/2; panelY=(height-panelH)/2;
        gridX=panelX+18; gridY=panelY+82; cellW=(panelW-36)/COLS;
    }

    @Override public void renderBackground(DrawContext c,int mx,int my,float d) {
        c.fill(0,0,width,height,0xC9000000);
    }

    @Override public void render(DrawContext c,int mx,int my,float delta) {
        renderBackground(c,mx,my,delta);
        round(c,panelX,panelY,panelW,panelH,18,0xF4111926);
        round(c,panelX+18,panelY+17,38,38,12,0xFF173F54);
        ClientFont.draw(c,"G",panelX+31,panelY+30,0xFF73DDF5);
        ClientFont.draw(c,"2027 FULL-BODY EMOTES",panelX+68,panelY+20,0xFFF2F7FC);
        ClientFont.draw(c,"36 animated routines · full player model moves in third-person",panelX+68,panelY+39,0xFF9BAEC2);
        List<EmoteManager.Emote> emotes=EmoteManager.all();
        for(int i=0;i<emotes.size();i++){
            int col=i%COLS,row=i/COLS,x=gridX+col*cellW,y=gridY+row*48;
            boolean hover=mx>=x&&mx<x+cellW-5&&my>=y&&my<y+40;
            round(c,x,y,cellW-5,40,9,hover?0xFF294257:0xFF1B2736);
            ClientFont.draw(c,emotes.get(i).name(),x+7,y+15,hover?0xFF8FE8F8:0xFFE6EDF5);
        }
        ClientFont.draw(c,"ESC · BACK",panelX+20,panelY+panelH-23,0xFF9BAEC2);
        super.render(c,mx,my,delta);
    }

    @Override public boolean mouseClicked(Click click,boolean doubled){
        if(click.button()!=0)return super.mouseClicked(click,doubled);
        int mx=(int)click.x(),my=(int)click.y();
        List<EmoteManager.Emote> emotes=EmoteManager.all();
        for(int i=0;i<emotes.size();i++){
            int col=i%COLS,row=i/COLS,x=gridX+col*cellW,y=gridY+row*48;
            if(mx>=x&&mx<x+cellW-5&&my>=y&&my<y+40){
                EmoteManager.trigger(emotes.get(i));client.setScreen(parent);return true;
            }
        }
        return true;
    }
    @Override public boolean keyPressed(KeyInput input){
        if(input.key()==GLFW.GLFW_KEY_ESCAPE||input.key()==GLFW.GLFW_KEY_G){client.setScreen(parent);return true;}
        return true;
    }
    @Override public void close(){client.setScreen(parent);}
    private static void round(DrawContext c,int x,int y,int w,int h,int radius,int color){
        int r=Math.min(radius,Math.min(w/2,h/2));
        for(int row=0;row<h;row++){
            int inset=0;
            if(row<r){double d=r-row-0.5;inset=r-(int)Math.floor(Math.sqrt(Math.max(0,r*r-d*d)));}
            else if(row>=h-r){double d=row-(h-r)+0.5;inset=r-(int)Math.floor(Math.sqrt(Math.max(0,r*r-d*d)));}
            c.fill(x+inset,y+row,x+w-inset,y+row+1,color);
        }
    }
}
