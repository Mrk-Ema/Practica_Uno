package com.mycompany.practicauno.backend;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author mrk-ema
 */
public class MenuExportador {

    private final ProductoDAO dao = new ProductoDAO();

    public String generarHTML() throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n")
                .append("<html lang=\"es\"><head><meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                .append("<title>JavaBeans Cafe - Menu</title><style>\n")
                .append("body{background:#121212;color:#e8e6e3;font-family:Arial,sans-serif;padding:25px}\n")
                .append("h1{font-size:22px}\n")
                .append(".subt{color:#999;font-size:13px}\n")
                .append("table{width:100%;border-collapse:collapse;font-size:13px}\n")
                .append("th{background:#26262a;color:#c49a6c;text-align:left;padding:8px}\n")
                .append("td{padding:8px;border-top:1px solid #333}\n")
                .append("img{width:60px;height:60px;object-fit:cover;border-radius:6px}\n")
                .append(".sin{color:#666}\n")
                .append("</style></head><body>")
                .append("<h1>Menu JavaBeans Cafe</h1>")
                .append("<div class=\"subt\">Productos con su imagen</div>");

        List<String[]> productos = dao.listarConFoto();
        sb.append("<table><thead><tr><th>Codigo</th><th>Nombre</th><th>Categoria</th><th>Precio</th><th>Foto</th></tr></thead><tbody>");
        if (productos.isEmpty()) {
            sb.append("<tr><td colspan=\"5\" class=\"sin\" style=\"text-align:center\">No hay productos</td></tr>");
        } else {
            for (String[] p : productos) {
                String foto = p[4].isEmpty()
                        ? "<span class=\"sin\">Sin imagen</span>"
                        : "<img src=\"data:image/png;base64," + p[4] + "\" alt=\"foto\">";
                sb.append("<tr>")
                        .append("<td>").append(p[0]).append("</td>")
                        .append("<td>").append(p[1]).append("</td>")
                        .append("<td>").append(p[2]).append("</td>")
                        .append("<td>Q ").append(p[3]).append("</td>")
                        .append("<td>").append(foto).append("</td>")
                        .append("</tr>");
            }
        }
        sb.append("</tbody></table></body></html>");
        return sb.toString();
    }
}