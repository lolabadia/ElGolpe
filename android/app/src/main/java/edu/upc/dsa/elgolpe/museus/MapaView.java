package edu.upc.dsa.elgolpe.museus;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dibuixa el mapa d'un museu (issue #59): un quadrat per casella, amb els mateixos colors que la web (museos.js).
 * Format: una fila per línia i les caselles separades per espais:
 *   #  paret   .  terra   B  caixa   E  entrada   S  sortida   O  obra   D  porta
 *   L  quadre de llum   P  porta elèctrica
 *   G1,1 G1,2...  camí del guarda 1, en ordre
 *   C1,1 és la càmera 1 i C1,2 C1,3... les caselles cap on mira
 * El mapa ocupa tot l'ample i l'alçada surt de la proporció files / columnes.
 */
public class MapaView extends View {

    private String[][] caselles = new String[0][0]; // [fila][columna]
    // per cada vigilant (G1, C1...), les seves caselles ordenades pel número: número -> {columna, fila}
    private final Map<String, TreeMap<Integer, int[]>> vigilants = new LinkedHashMap<>();

    private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linia = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

    public MapaView(Context context, AttributeSet attrs) {
        super(context, attrs);
        linia.setStyle(Paint.Style.STROKE);
        linia.setStrokeCap(Paint.Cap.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
        text.setFakeBoldText(true);
    }

    /** Llegeix les files del mapa (les de GET /museos/{id}) i el torna a dibuixar. */
    public void setMapa(List<String> files) {
        vigilants.clear();
        caselles = new String[files.size()][];
        for (int y = 0; y < files.size(); y++) {
            caselles[y] = files.get(y).trim().split("\\s+");
            for (int x = 0; x < caselles[y].length; x++) {
                String casella = caselles[y][x];
                if (!casella.contains(",")) continue;
                // casella d'un vigilant: "G1,2" -> nom "G1", número 2
                String[] parts = casella.split(",");
                if (!vigilants.containsKey(parts[0])) vigilants.put(parts[0], new TreeMap<>());
                vigilants.get(parts[0]).put(Integer.parseInt(parts[1]), new int[]{x, y});
            }
        }
        requestLayout(); // pot canviar l'alçada
        invalidate();
    }

    private int columnes() {
        return caselles.length == 0 ? 0 : caselles[0].length;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int ample = MeasureSpec.getSize(widthMeasureSpec);
        int alt = 0;
        if (columnes() > 0) alt = ample / columnes() * caselles.length;
        setMeasuredDimension(ample, alt);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (columnes() == 0) return;
        float costat = (float) (getWidth() / columnes()); // enter perquè les caselles no deixin ratlles
        text.setTextSize(costat * 0.5f);
        linia.setStrokeWidth(costat * 0.15f);

        // 1. les caselles
        for (int y = 0; y < caselles.length; y++) {
            for (int x = 0; x < caselles[y].length; x++) {
                pintura.setColor(color(caselles[y][x]));
                canvas.drawRect(x * costat, y * costat, (x + 1) * costat, (y + 1) * costat, pintura);
            }
        }

        // 2. els vigilants: el guarda va d'una casella a la següent i la càmera mira cap a totes les altres
        for (Map.Entry<String, TreeMap<Integer, int[]>> v : vigilants.entrySet()) {
            boolean esGuarda = v.getKey().startsWith("G");
            linia.setColor(esGuarda ? Color.RED : Color.parseColor("#800080"));
            List<int[]> punts = new ArrayList<>(v.getValue().values());
            for (int i = 1; i < punts.size(); i++) {
                int[] des = esGuarda ? punts.get(i - 1) : punts.get(0);
                int[] fins = punts.get(i);
                canvas.drawLine(centre(des[0], costat), centre(des[1], costat),
                        centre(fins[0], costat), centre(fins[1], costat), linia);
            }
        }

        // 3. les lletres, al damunt de tot: E, S, O i el nom del vigilant a la seva primera casella
        for (int y = 0; y < caselles.length; y++) {
            for (int x = 0; x < caselles[y].length; x++) {
                String casella = caselles[y][x];
                String lletra = null;
                text.setColor(Color.BLACK);
                if (casella.equals("E") || casella.equals("S") || casella.equals("O")) {
                    lletra = casella;
                } else if (casella.endsWith(",1")) {
                    lletra = casella.split(",")[0];
                    text.setColor(casella.startsWith("G") ? Color.RED : Color.parseColor("#800080"));
                }
                if (lletra == null) continue;
                // drawText posa el text sobre la línia base: es baixa una mica perquè quedi centrat
                float baseText = centre(y, costat) - (text.descent() + text.ascent()) / 2;
                canvas.drawText(lletra, centre(x, costat), baseText, text);
            }
        }
    }

    private float centre(int casella, float costat) {
        return casella * costat + costat / 2;
    }

    /** Els mateixos colors que museos.js de la web. */
    private int color(String casella) {
        if (casella.startsWith("G")) return Color.parseColor("#ffcccc");
        if (casella.startsWith("C")) return Color.parseColor("#e5d4f2");
        switch (casella) {
            case "#": return Color.parseColor("#333333");
            case "B": return Color.parseColor("#b5835a");
            case "E": return Color.parseColor("#99ff99");
            case "S": return Color.parseColor("#99ccff");
            case "O": return Color.parseColor("#ffdd55");
            case "D": return Color.parseColor("#8b4513");
            case "L": return Color.parseColor("#ffff00");
            case "P": return Color.parseColor("#3366cc");
            default: return Color.parseColor("#eeeeee"); // terra i el que no es conegui
        }
    }
}
