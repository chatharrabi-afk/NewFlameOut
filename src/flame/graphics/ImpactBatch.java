package flame.graphics;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.graphics.gl.*;
import arc.math.*;

public class ImpactBatch extends SpriteBatch{
    public float u, v, u2, v2;
    public float rx, ry;
    public float lastRotation;
    public boolean heavyShader = false;
    public boolean useColor = false;
    public boolean canChangeShader = true;
    boolean white = false;
    float[] svt = new float[1024 * SPRITE_SIZE];
    float[] quadVerts = new float[SPRITE_SIZE];

    public static ImpactBatch batch;
    static Batch lastBatch;

    public static void init(){
        batch = new ImpactBatch();
    }
    public static void beginSwap(){
        lastBatch = Core.batch;
        Mat proj = Draw.proj(), trans = Draw.trans();
        Core.batch = batch;
        Draw.proj(proj);
        Draw.trans(trans);
    }
    public static void endSwap(){
        Draw.flush();
        Core.batch = lastBatch;
    }

    public void setWhite(boolean w){
        white = w;
    }

    public Texture getTexture(){
        return lastTexture;
    }

    @Override
    protected void draw(Texture texture, float[] spriteVertices, int offset, int count){
        float color = Color.whiteFloatBits;
        float mixColor = white ? Color.whiteFloatBits : Color.blackFloatBits;

        int maxCount = Math.min(count, svt.length);
        for(int i = 0; i < maxCount; i += VERTEX_SIZE){
            int src = offset + i;
            svt[i] = spriteVertices[src];
            svt[i + 1] = spriteVertices[src + 1];
            svt[i + 2] = color;
            svt[i + 3] = spriteVertices[src + 3];
            svt[i + 4] = spriteVertices[src + 4];
            svt[i + 5] = mixColor;
        }

        super.draw(texture, svt, 0, maxCount);

        u = v = 0f;
        u2 = v2 = 1f;
        lastRotation = 0f;
    }

    @Override
    protected void draw(TextureRegion region, float x, float y, float originX, float originY, float width, float height, float rotation){
        if(heavyShader && idx >= SPRITE_SIZE){
            flush();
        }

        float[] vertices = quadVerts;

        if(!Mathf.zero(rotation)){
            float worldOriginX = x + originX;
            float worldOriginY = y + originY;
            float fx = -originX;
            float fy = -originY;
            float fx2 = width - originX;
            float fy2 = height - originY;

            float cos = Mathf.cosDeg(rotation);
            float sin = Mathf.sinDeg(rotation);

            float x1 = cos * fx - sin * fy + worldOriginX;
            float y1 = sin * fx + cos * fy + worldOriginY;
            float x2 = cos * fx - sin * fy2 + worldOriginX;
            float y2 = sin * fx + cos * fy2 + worldOriginY;
            float x3 = cos * fx2 - sin * fy2 + worldOriginX;
            float y3 = sin * fx2 + cos * fy2 + worldOriginY;
            float x4 = x1 + (x3 - x2);
            float y4 = y3 - (y2 - y1);

            float u = region.u;
            float v = region.v2;
            float u2 = region.u2;
            float v2 = region.v;

            float color = useColor ? this.colorPacked : Color.whiteFloatBits;
            float mixColor = white ? Color.whiteFloatBits : Color.blackFloatBits;

            vertices[0] = x1;
            vertices[1] = y1;
            vertices[2] = color;
            vertices[3] = u;
            vertices[4] = v;
            vertices[5] = mixColor;

            vertices[6] = x2;
            vertices[7] = y2;
            vertices[8] = color;
            vertices[9] = u;
            vertices[10] = v2;
            vertices[11] = mixColor;

            vertices[12] = x3;
            vertices[13] = y3;
            vertices[14] = color;
            vertices[15] = u2;
            vertices[16] = v2;
            vertices[17] = mixColor;

            vertices[18] = x4;
            vertices[19] = y4;
            vertices[20] = color;
            vertices[21] = u2;
            vertices[22] = v;
            vertices[23] = mixColor;
        }else{
            float fx2 = x + width;
            float fy2 = y + height;
            float u = region.u;
            float v = region.v2;
            float u2 = region.u2;
            float v2 = region.v;

            float color = useColor ? this.colorPacked : Color.whiteFloatBits;
            float mixColor = white ? Color.whiteFloatBits : Color.blackFloatBits;

            vertices[0] = x;
            vertices[1] = y;
            vertices[2] = color;
            vertices[3] = u;
            vertices[4] = v;
            vertices[5] = mixColor;

            vertices[6] = x;
            vertices[7] = fy2;
            vertices[8] = color;
            vertices[9] = u;
            vertices[10] = v2;
            vertices[11] = mixColor;

            vertices[12] = fx2;
            vertices[13] = fy2;
            vertices[14] = color;
            vertices[15] = u2;
            vertices[16] = v2;
            vertices[17] = mixColor;

            vertices[18] = fx2;
            vertices[19] = y;
            vertices[20] = color;
            vertices[21] = u2;
            vertices[22] = v;
            vertices[23] = mixColor;
        }

        super.draw(region.texture, vertices, 0, SPRITE_SIZE);

        u = region.u;
        v = region.v;
        u2 = region.u2;
        v2 = region.v2;
        lastRotation = rotation;
    }

    @Override
    protected void setShader(Shader shader, boolean apply){
        if(!canChangeShader) return;
        super.setShader(shader, apply);
    }
}
