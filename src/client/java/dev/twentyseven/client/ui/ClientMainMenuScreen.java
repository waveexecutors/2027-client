package dev.twentyseven.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ClientMainMenuScreen extends Screen {
    private int buttonX, buttonY, buttonW;
    private final int buttonH = 30;
    private static final String[] BUTTONS = {"SINGLEPLAYER","MULTIPLAYER","SETTINGS","2027 MUSIC","QUIT GAME"};

    public ClientMainMenuScreen() { super(Text.literal("2027 Client")); }
    @Override public boolean shouldPause() { return false; }

    @Override protected void init() {
        buttonW = Math.min(255, Math.max(180, width / 3));
        buttonX = Math.max(20, width / 2 - buttonW / 2);
        buttonY = height / 2 - 2;
    }

    @Override public void renderBackground(DrawContext c,int mx,int my,float delta) {
        c.fill(0,0,width,height,0xFF080D16);
        for(int i=0;i<height;i+=2){
            int alpha=(int)(Math.sin((i+System.currentTimeMillis()/18.0)*0.012)*8+12);
            c.fill(0,i,width,i+2,(Math.max(0,Math.min(24,alpha))<<24)|0x001A3851);
        }
    }

    @Override public void render(DrawContext c,int mx,int my,float delta) {
        renderBackground(c,mx,my,delta);
        int logoX=width/2-37,logoY=height/2-155;
        round(c,logoX,logoY,74,74,23,0xFF14394E);
        round(c,logoX+5,logoY+5,64,64,19,0xFF0D1A2A);
        ClientFont.draw(c,"27",logoX+18,logoY+25,0xFF77E6F6);
        ClientFont.draw(c,"2027 CLIENT",width/2-75,logoY+86,0xFFF3F7FC);
        ClientFont.draw(c,"FABRIC 1.21.11  ·  PvP / UTILITY",width/2-102,logoY+105,0xFF8EA4BA);
        long anim=System.currentTimeMillis();
        int accent=(int)(Math.sin(anim/950.0)*24+190);
        c.fill(width/2-80,logoY+124,width/2+80,logoY+126,0xFF000000|0x00507080);
        c.fill(width/2-25,logoY+124,width/2+25,logoY+126,0xFF55D8F1);

        for(int i=0;i<BUTTONS.length;i++){
            int y=buttonY+i*38;
            boolean hover=mx>=buttonX&&mx<=buttonX+buttonW&&my>=y&&my<=y+buttonH;
            round(c,buttonX,y,buttonW,buttonH,10,hover?0xFF244256:0xFF172434);
            round(c,buttonX+2,y+2,buttonW-4,buttonH-4,8,hover?0xFF1A3348:0xFF111B29);
            ClientFont.draw(c,BUTTONS[i],buttonX+18,y+11,hover?0xFF8DE9F8:0xFFE5EDF6);
            ClientFont.draw(c,"›",buttonX+buttonW-24,y+9,hover?0xFF8DE9F8:0xFF7890A8);
        }
        ClientFont.draw(c,"2027 CLIENT  ·  COMMUNITY BUILD",12,height-22,0xFF647D95);
        ClientFont.draw(c,"RIGHT SHIFT  ·  CLICK GUI",width-170,height-22,0xFF647D95);
        super.render(c,mx,my,delta);
    }

    @Override public boolean mouseClicked(Click click,boolean doubled){
        if(click.button()!=0)return super.mouseClicked(click,doubled);
        int mx=(int)click.x(),my=(int)click.y();
        for(int i=0;i<BUTTONS.length;i++){
            int y=buttonY+i*38;
            if(mx<buttonX||mx>buttonX+buttonW||my<y||my>y+buttonH)continue;
            switch(i){
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this,client.options));
                case 3 -> client.setScreen(new dev.twentyseven.client.music.MusicPlayerScreen(this));
                case 4 -> client.scheduleStop();
            }
            return true;
        }
        return true;
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){
        if(input.key()==GLFW.GLFW_KEY_ESCAPE)return true;
        return super.keyPressed(input);
    }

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
