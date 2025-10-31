package com.example.rickandmorty.Utils;

import android.graphics.*;
import com.squareup.picasso.Transformation;

public class TransformacionCircular implements Transformation {
    @Override
    public Bitmap transform(Bitmap fuente) {
        int tamaño = Math.min(fuente.getWidth(), fuente.getHeight());
        int x = (fuente.getWidth() - tamaño) / 2;
        int y = (fuente.getHeight() - tamaño) / 2;

        Bitmap bitmapCuadrado = Bitmap.createBitmap(fuente, x, y, tamaño, tamaño);
        if (bitmapCuadrado != fuente) {
            fuente.recycle();
        }

        Bitmap bitmap = Bitmap.createBitmap(tamaño, tamaño, fuente.getConfig());
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        BitmapShader shader = new BitmapShader(bitmapCuadrado,
                BitmapShader.TileMode.CLAMP, BitmapShader.TileMode.CLAMP);
        paint.setShader(shader);
        paint.setAntiAlias(true);

        float radio = tamaño / 2f;
        canvas.drawCircle(radio, radio, radio, paint);

        bitmapCuadrado.recycle();
        return bitmap;
    }

    @Override
    public String key() {
        return "circulo";
    }
}
