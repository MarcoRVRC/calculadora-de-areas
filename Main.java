import javax.swing.*;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.DoubleUnaryOperator;
import javax.imageio.ImageIO;

/**
 * Main.java
 * Calculadora de área entre funciones (Simpson) + gráfica Swing + exportar PNG
 */
public class Main {
    static Map<String, DoubleUnaryOperator> funciones = new LinkedHashMap<>();

    static {
        // Polinomiales
        funciones.put("x", x -> x);
        funciones.put("x^2", x -> x * x);
        funciones.put("x^3", x -> x * x * x);
        funciones.put("x^2 + 3x - 1", x -> x * x + 3 * x - 1);
        // Trigonométricas
        funciones.put("sin(x)", x -> Math.sin(x));
        funciones.put("cos(x)", x -> Math.cos(x));
        funciones.put("tan(x)", x -> Math.tan(x));
        // Exponenciales/Log
        funciones.put("e^x", x -> Math.exp(x));
        funciones.put("ln(x) (x>0)", x -> Math.log(x));
        // Racionales
        funciones.put("1/x", x -> 1 / x);
        funciones.put("(x+1)/(x^2+1)", x -> (x + 1) / (x * x + 1));
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Calculadora de área entre funciones (Simpson) ===\n");
        String[] keys = funciones.keySet().toArray(new String[0]);

        int idxF = menuSeleccion(sc, keys, "f(x)");
        int idxG = menuSeleccion(sc, keys, "g(x)");

        DoubleUnaryOperator f = (idxF == keys.length) ? ParserFuncion.parse(leerFuncion(sc, "f(x) personalizada: ")) : funciones.get(keys[idxF]);
        DoubleUnaryOperator g = (idxG == keys.length) ? ParserFuncion.parse(leerFuncion(sc, "g(x) personalizada: ")) : funciones.get(keys[idxG]);

        double a = leerDouble(sc, "Ingrese limite inferior a: ");
        double b = leerDouble(sc, "Ingrese limite superior b (debe ser mayor que a): ", a);
        int n = leerEntero(sc, "Ingrese numero de subintervalos (par, ejemplo 1000): ", 2, Integer.MAX_VALUE);
        if (n % 2 != 0) n++;

        if (!validarDominio(f, a, b) || !validarDominio(g, a, b)) {
            System.out.println("Error: alguna funcion no es valida en el intervalo dado.");
            System.exit(1);
        }

        double area = calcularAreaSimpson(a, b, n, f, g);
        System.out.printf("\nArea aproximada entre f y g en [%.6f, %.6f] (Simpson, n=%d): %.10f\n", a, b, n, area);

        SwingUtilities.invokeLater(() -> {
            GraficaSwing graf = new GraficaSwing(f, g, a, b, (idxF==keys.length?"f personalizada":keys[idxF]), (idxG==keys.length?"g personalizada":keys[idxG]));
            graf.setVisible(true);
        });
        sc.close();
    }

    static int menuSeleccion(Scanner sc, String[] keys, String label) {
        System.out.println("Seleccione " + label + ":");
        for (int i = 0; i < keys.length; i++) System.out.printf("%2d) %s\n", i + 1, keys[i]);
        System.out.printf("%2d) Personalizada\n", keys.length + 1);
        return leerEntero(sc, "Opcion: ", 1, keys.length + 1) - 1;
    }

    static String leerFuncion(Scanner sc, String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }
    static boolean validarDominio(DoubleUnaryOperator f, double a, double b) { int muestras=1000; for(int i=0;i<=muestras;i++){double x=a+i*(b-a)/muestras; try{double v=f.applyAsDouble(x); if(!Double.isFinite(v)) return false;}catch(Exception e){return false;} } return true; }
    static int leerEntero(Scanner sc,String prompt,int min,int max){int val;while(true){try{System.out.print(prompt); val=Integer.parseInt(sc.nextLine().trim());if(val<min||val>max)throw new Exception();return val;}catch(Exception e){System.out.printf("Entrada invalida. Debe ser un entero entre %d y %d.\n",min,max);}}}
    static double leerDouble(Scanner sc,String prompt){while(true){try{System.out.print(prompt); return Double.parseDouble(sc.nextLine().trim());}catch(Exception e){System.out.println("Entrada invalida. Ingrese un numero real.");}}}
    static double leerDouble(Scanner sc,String prompt,double minA){double val;while(true){val=leerDouble(sc,prompt);if(val>minA)return val;System.out.println("Debe ser mayor que "+minA+".");}}
    public static double calcularAreaSimpson(double a,double b,int n,DoubleUnaryOperator f,DoubleUnaryOperator g){if(n%2!=0)n++;double h=(b-a)/n,suma=0.0;for(int i=0;i<=n;i++){double x=a+i*h,fx=Math.abs(f.applyAsDouble(x)-g.applyAsDouble(x));suma+=(i==0||i==n)?fx:(i%2==0?2*fx:4*fx);}return suma*h/3.0;}
}

class GraficaSwing extends JFrame{
    final DoubleUnaryOperator f,g;
    final double a,b;
    final String labelF,labelG;
    public GraficaSwing(DoubleUnaryOperator f,DoubleUnaryOperator g,double a,double b,String labelF,String labelG){
        this.f=f; this.g=g; this.a=a; this.b=b; this.labelF=labelF; this.labelG=labelG;
        setTitle("Gráfica: "+labelF+" - "+labelG);
        setSize(900,620); setLocationRelativeTo(null); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        PanelGraf panel=new PanelGraf(); add(panel,BorderLayout.CENTER);
        JButton btnGuardar=new JButton("Exportar PNG");
        btnGuardar.addActionListener(e->{
            try{
                BufferedImage img=new BufferedImage(panel.getWidth(),panel.getHeight(),BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2=img.createGraphics(); panel.paint(g2); g2.dispose();
                String nombre="grafica.png";
                ImageIO.write(img,"png",new File(nombre));
                JOptionPane.showMessageDialog(this,"Imagen guardada como "+nombre);
            }catch(Exception ex){ex.printStackTrace();}
        });
        add(btnGuardar,BorderLayout.SOUTH);
    }
    class PanelGraf extends JPanel{
        final int MARGIN=60;
        protected void paintComponent(Graphics g0){
            super.paintComponent(g0);
            Graphics2D g2=(Graphics2D)g0;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int W=getWidth(),H=getHeight(); g2.setColor(Color.WHITE); g2.fillRect(0,0,W,H);
            int samples=Math.max(200,W); double[] xs=new double[samples+1],yf=new double[samples+1],yg=new double[samples+1];
            double minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
            for(int i=0;i<=samples;i++){double t=(double)i/samples; double x=a+(b-a)*t; xs[i]=x;
                double vF=safeEval(f,x),vG=safeEval(g,x); yf[i]=vF; yg[i]=vG; minY=Math.min(minY,Math.min(vF,vG)); maxY=Math.max(maxY,Math.max(vF,vG));}
            if(Math.abs(maxY-minY)<1e-6){maxY+=1.0; minY-=1.0;}
            double plotW=W-2*MARGIN,plotH=H-2*MARGIN;
            g2.setColor(Color.LIGHT_GRAY); g2.drawRect(MARGIN,MARGIN,(int)plotW,(int)plotH);
            int ticks=6; g2.setColor(Color.DARK_GRAY);
            for(int i=0;i<=ticks;i++){int px=MARGIN+(int)(i*plotW/ticks); g2.drawLine(px,MARGIN+(int)plotH,px,MARGIN+(int)plotH+4); String label=String.format("%.2f", a + i * (b - a) / ticks); g2.drawString(label, px - 10, MARGIN + (int)plotH + 20);}
            for(int i=0;i<=ticks;i++){int py=MARGIN+(int)(i*plotH/ticks); g2.drawLine(MARGIN-4,py,MARGIN,py); double valY=maxY - i*(maxY-minY)/ticks; String yLabel=String.format("%.2f",valY); g2.drawString(yLabel,5,py+5);}
            // Area entre curvas
            GeneralPath areaPath=new GeneralPath();
            for(int i=0;i<=samples;i++){double t=(double)i/samples; int px=MARGIN+(int)(t*plotW); int py=(int)(MARGIN + (maxY - Math.max(yf[i],yg[i]))/(maxY-minY)*plotH); if(i==0) areaPath.moveTo(px,py); else areaPath.lineTo(px,py);} 
            for(int i=samples;i>=0;i--){double t=(double)i/samples; int px=MARGIN+(int)(t*plotW); int py=(int)(MARGIN + (maxY - Math.min(yf[i],yg[i]))/(maxY-minY)*plotH); areaPath.lineTo(px,py);} 
            areaPath.closePath(); g2.setColor(new Color(30,144,255,80)); g2.fill(areaPath);
            // Dibujar funciones
            g2.setStroke(new BasicStroke(2f)); g2.setColor(Color.RED); dibujarFuncion(g2,xs,yf,a,b,minY,maxY,plotW,plotH);
            g2.setColor(Color.BLUE); dibujarFuncion(g2,xs,yg,a,b,minY,maxY,plotW,plotH);
            // Leyenda
            g2.setColor(Color.BLACK); g2.drawString("f(x) = "+labelF, MARGIN, 20); g2.drawString("g(x) = "+labelG, MARGIN, 40);
        }
        double safeEval(DoubleUnaryOperator fn,double x){ try{return fn.applyAsDouble(x);}catch(Exception e){return Double.NaN;} }
        void dibujarFuncion(Graphics2D g2,double[] xs,double[] ys,double a,double b,double minY,double maxY,double plotW,double plotH){
            for(int i=0;i<xs.length-1;i++){
                if(Double.isFinite(ys[i])&&Double.isFinite(ys[i+1])){
                    int x1=(int)(MARGIN+(xs[i]-a)/(b-a)*plotW);
                    int y1=(int)(MARGIN+(maxY-ys[i])/(maxY-minY)*plotH);
                    int x2=(int)(MARGIN+(xs[i+1]-a)/(b-a)*plotW);
                    int y2=(int)(MARGIN+(maxY-ys[i+1])/(maxY-minY)*plotH);
                    g2.drawLine(x1,y1,x2,y2);
                }
            }
        }
    }
}

// Parser matemático básico para funciones personalizadas
class ParserFuncion {
    private String expr;
    private int pos = -1, ch;

    public static DoubleUnaryOperator parse(String str) {
        ParserFuncion p = new ParserFuncion();
        p.expr = str.replaceAll("\\s+", "");
        return x -> p.parseExpr(x);
    }

    private double parseExpr(double x) {
        pos = -1;
        nextChar();
        double v = parseExpression(x);
        if (pos < expr.length()) throw new RuntimeException("Caracter inesperado: " + (char)ch);
        return v;
    }

    private void nextChar() { ch = (++pos < expr.length()) ? expr.charAt(pos) : -1; }
    private boolean eat(int charToEat) { while (ch == ' ') nextChar(); if (ch == charToEat) { nextChar(); return true; } return false; }

    private double parseExpression(double x) {
        double v = parseTerm(x);
        while (true) {
            if      (eat('+')) v += parseTerm(x);
            else if (eat('-')) v -= parseTerm(x);
            else return v;
        }
    }

    private double parseTerm(double x) {
        double v = parseFactor(x);
        while (true) {
            if      (eat('*')) v *= parseFactor(x);
            else if (eat('/')) v /= parseFactor(x);
            else return v;
        }
    }

    private double parseFactor(double x) {
        if (eat('+')) return parseFactor(x);
        if (eat('-')) return -parseFactor(x);
        double v;
        int start = this.pos;
        if (eat('(')) {
            v = parseExpression(x);
            eat(')');
        } else if ((ch >= '0' && ch <= '9') || ch == '.') {
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
            v = Double.parseDouble(expr.substring(start, this.pos));
        } else if (ch >= 'a' && ch <= 'z') {
            while (ch >= 'a' && ch <= 'z') nextChar();
            String func = expr.substring(start, this.pos);
            if (func.equals("x")) return x;
            v = parseFactor(x);
            switch (func) {
                case "sin": v = Math.sin(v); break;
                case "cos": v = Math.cos(v); break;
                case "tan": v = Math.tan(v); break;
                case "exp": v = Math.exp(v); break;
                case "ln": v = Math.log(v); break;
                default: throw new RuntimeException("Funcion desconocida: " + func);
            }
        } else {
            throw new RuntimeException("Error inesperado en expresion");
        }
        if (eat('^')) v = Math.pow(v, parseFactor(x));
        return v;
    }
}
