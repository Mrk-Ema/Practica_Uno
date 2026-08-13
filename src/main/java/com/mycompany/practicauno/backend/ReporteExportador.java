package com.mycompany.practicauno.backend;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author mrk-ema
 */
public class ReporteExportador {

    private final ReporteDAO dao = new ReporteDAO();

    public String generarHTML(String desde, String hasta) throws SQLException {
        String[] resumen = dao.resumenFlujoCaja(desde, hasta);
        return build(
                buildHead(),
                buildBody(
                        buildResumen(resumen),
                        buildFlujoMovimientos(desde, hasta),
                        buildTopTabla(desde, hasta),
                        buildStockTabla())
        );
    }

    private String buildHead() {
        return "<!DOCTYPE html>\n"
                + "<html lang=\"es\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">"
                + "<title>JavaBeans Cafe - Reportes</title><style>\n"
                + "body{background:#121212;color:#e8e6e3;font-family:Arial,sans-serif;padding:25px}\n"
                + "h1{font-size:22px}\n"
                + "h2{font-size:16px;color:#c49a6c}\n"
                + ".subt{color:#999;font-size:13px}\n"
                + ".tab{border:1px solid #333;background:#1d1d1f;color:#e8e6e3;padding:8px 14px;cursor:pointer}\n"
                + ".tab.activo{background:#c49a6c;color:#111;font-weight:bold}\n"
                + ".seccion{display:none;border:1px solid #333;padding:15px}\n"
                + ".seccion.activa{display:block}\n"
                + ".tarjeta{background:#1d1d1f;border:1px solid #333;padding:12px;margin-bottom:8px}\n"
                + ".tarjeta .etiqueta{font-size:12px;color:#999}\n"
                + ".tarjeta .valor{font-size:20px;font-weight:bold}\n"
                + "table{width:100%;border-collapse:collapse;font-size:13px}\n"
                + "th{background:#26262a;color:#c49a6c;text-align:left;padding:8px}\n"
                + "td{padding:7px 8px;border-top:1px solid #333}\n"
                + ".numero{text-align:right}\n"
                + ".ok{color:#7cbd8c}.mal{color:#d98d8d}\n"
                + "</style></head>";
    }

    private String buildBody(String resumen, String flujo, String top, String stock) {
        return "<body>"
                + "<h1>Reportes JavaBeans Cafe</h1>"
                + "<div class=\"subt\">Inventario, ventas y nomina</div>"
                + "<div class=\"tabs\">"
                + "<button class=\"tab activo\" id=\"t1\" onclick=\"pestana(1)\">Flujo de caja</button>"
                + "<button class=\"tab\" id=\"t2\" onclick=\"pestana(2)\">Mas vendidos</button>"
                + "<button class=\"tab\" id=\"t3\" onclick=\"pestana(3)\">Insumos bajo stock</button>"
                + "</div>"
                + "<div>"
                + "<div class=\"seccion activa\" id=\"s1\">" + resumen + flujo + "</div>"
                + "<div class=\"seccion\" id=\"s2\">" + top + "</div>"
                + "<div class=\"seccion\" id=\"s3\">" + stock + "</div>"
                + "</div>"
                + "<script>function pestana(n){"
                + "for(let i=1;i<=3;i++){"
                + "document.getElementById('s'+i).className='seccion'+(i===n?' activa':'');"
                + "document.getElementById('t'+i).className='tab'+(i===n?' activo':'');"
                + "}"
                + "}</script>"
                + "</body></html>";
    }

    private String buildResumen(String[] r) {
        String clase = r[3].equals("GANANCIA") ? "ok" : "mal";
        return "<div class=\"tarjetas\">"
                + "<div class=\"tarjeta\"><div class=\"etiqueta\">Ingresos</div>"
                + "<div class=\"valor ok\">Q " + r[0] + "</div></div>"
                + "<div class=\"tarjeta\"><div class=\"etiqueta\">Egresos</div>"
                + "<div class=\"valor mal\">Q " + r[1] + "</div></div>"
                + "<div class=\"tarjeta\"><div class=\"etiqueta\">Balance</div>"
                + "<div class=\"valor " + clase + "\">Q " + r[2] + "</div></div>"
                + "</div>";
    }

    private String buildFlujoMovimientos(String desde, String hasta) throws SQLException {
        java.util.List<String[]> movimientos = new java.util.ArrayList<>();
        for (String[] f : dao.listarIngresos(desde, hasta)) {
            movimientos.add(new String[]{"Ingreso", "Mesa " + f[0] + " - " + f[1], f[3].substring(0, 10), f[2]});
        }
        for (String[] f : dao.listarEgresosNomina(desde, hasta)) {
            movimientos.add(new String[]{"Egreso", "Nomina - " + f[1], f[0], f[2]});
        }
        for (String[] f : dao.listarEgresosCompras(desde, hasta)) {
            movimientos.add(new String[]{"Egreso", "Compra - " + f[1], f[0].substring(0, 10), f[2]});
        }
        java.util.Comparator<String[]> porFecha = (a, b) -> b[2].compareTo(a[2]);
        movimientos.sort(porFecha);
        return "<h2 style=\"margin:0 0 12px;font-size:17px\">Movimientos</h2>"
                + hacerTabla(
                        new String[]{"Tipo", "Detalle", "Fecha", "Monto"},
                        movimientos, new int[]{3});
    }

    private String buildTopTabla(String desde, String hasta) throws SQLException {
        return "<h2 style=\"margin:0 0 12px;font-size:17px\">Top de productos mas vendidos</h2>"
                + hacerTabla(
                        new String[]{"#", "Producto", "Cantidad", "Total"},
                        conPosicion(dao.productosMasVendidos(desde, hasta)), new int[]{3});
    }

    private String buildStockTabla() throws SQLException {
        return "<h2 style=\"margin:0 0 12px;font-size:17px\">Insumos agotandose</h2>"
                + hacerTabla(
                        new String[]{"Codigo", "Insumo", "Stock", "Minimo", "Costo"},
                        dao.insumosBajoStock(), new int[]{});
    }

    private List<String[]> conPosicion(List<String[]> filas) {
        for (int i = 0; i < filas.size(); i++) {
            String[] original = filas.get(i);
            String[] conPos = new String[original.length + 1];
            conPos[0] = String.valueOf(i + 1);
            System.arraycopy(original, 0, conPos, 1, original.length);
            filas.set(i, conPos);
        }
        return filas;
    }

    private String hacerTabla(String[] cabeceras, List<String[]> filas, int[] numericas) {
        StringBuilder sb = new StringBuilder("<table><thead><tr>");
        for (String cabecera : cabeceras) {
            sb.append("<th>").append(cabecera).append("</th>");
        }
        sb.append("</tr></thead><tbody>");
        if (filas.isEmpty()) {
            sb.append("<td colspan=\"").append(cabeceras.length)
              .append("\" style=\"text-align:center;color:var(--dim)\">Sin datos</td>");
        } else {
            for (String[] fila : filas) {
                sb.append("<tr>");
                for (int i = 0; i < fila.length; i++) {
                    boolean num = contiene(numericas, i);
                    sb.append("<td").append(num ? " class=\"numero\"" : "").append(">")
                      .append(fila[i]).append("</td>");
                }
                sb.append("</tr>");
            }
        }
        sb.append("</tbody></table>");
        return sb.toString();
    }

    private boolean contiene(int[] arr, int v) {
        for (int x : arr) {
            if (x == v) {
                return true;
            }
        }
        return false;
    }

    private String build(String head, String body) {
        return head + body;
    }
}