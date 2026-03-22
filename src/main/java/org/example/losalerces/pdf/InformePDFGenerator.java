package org.example.losalerces.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import com.lowagie.text.pdf.draw.LineSeparator;
import org.example.losalerces.model.Estudio;
import org.example.losalerces.model.Paciente;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;

public class InformePDFGenerator {


    private static void agregarEncabezado(Document document) throws Exception {

        // ===== TÍTULO ARRIBA =====
        Font titulo = new Font(Font.TIMES_ROMAN, 12, Font.BOLD);
        Paragraph tituloP = new Paragraph("INSTITUTO MÉDICO LOS ALERCES", titulo);
        tituloP.setAlignment(Element.ALIGN_CENTER);
        document.add(tituloP);


        // ===== TABLA LOGO + TEXTO =====
        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1.5f, 6}); // Logo más pequeño, texto más grande

        // ===== LOGO =====
        Image logo = Image.getInstance(InformePDFGenerator.class.getResource("/img/logo.png"));
        logo.scaleToFit(70, 70);
        logo.setAlignment(Image.ALIGN_CENTER);

        PdfPCell celdaLogo = new PdfPCell(logo);
        celdaLogo.setBorder(Rectangle.NO_BORDER);
        celdaLogo.setHorizontalAlignment(Element.ALIGN_CENTER);
        celdaLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        tabla.addCell(celdaLogo);

        // ===== TEXTO =====
        Font normal = new Font(Font.TIMES_ROMAN, 10);
        Font negrita = new Font(Font.TIMES_ROMAN, 10, Font.BOLD);

        Paragraph texto = new Paragraph();
        texto.add(new Chunk("Dra. Ada N. García", negrita));
        texto.add(new Chunk(" – Especialista en Gastroenterología.\n", normal));
        texto.add(new Chunk("Miembro titular de la Soc. Argentina de Gastroenterología (SAGE).\n", normal));
        texto.add(new Chunk("Miembro titular de la Asociación Argentina de Endoscopistas Digestivos (AAED).\n\n", normal));
        texto.add(new Chunk("M.P. 1624 – M.N. 80.094", normal));

        texto.setAlignment(Element.ALIGN_LEFT);

        PdfPCell celdaTexto = new PdfPCell(texto);
        celdaTexto.setBorder(Rectangle.NO_BORDER);
        celdaTexto.setVerticalAlignment(Element.ALIGN_MIDDLE);
        tabla.addCell(celdaTexto);

        document.add(tabla);

        // ===== LÍNEA SEPARADORA =====
        LineSeparator linea = new LineSeparator();
        linea.setOffset(-5);
        document.add(new Chunk(linea));
    }

    public static File generarInforme(
            Paciente paciente,
            Estudio estudio,
            Map<String, String> informe,
            boolean esTerapeutica, Map<File, Boolean> imagenesSeleccionadas
    ) throws Exception {

        String tipo = estudio.getTipoEstudio().toUpperCase();
        String archivo = "Informe_" + tipo + ".pdf";

        File carpeta = new File(estudio.getCarpeta());
        if (!carpeta.exists()) carpeta.mkdirs();

        // ARCHIVO PDF
        File pdf = new File(carpeta, archivo);

        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(
                document,
                new FileOutputStream(pdf)
        );

        document.open();
        agregarEncabezado(document);

        // ===== FUENTES =====
        Font tituloInforme = new Font(Font.HELVETICA, 11, Font.BOLD);
        Font subtitulo = new Font(Font.HELVETICA, 11, Font.BOLD);
        Font normal = new Font(Font.HELVETICA, 10);

        String tipoEstudio = estudio.getTipoEstudio().toUpperCase();

        String tituloTexto;

        if (tipoEstudio.contains("COLON")) {
            tituloTexto = "VIDEOCOLONOSCOPIA";
        } else if (tipoEstudio.contains("GASTRO")) {
            tituloTexto = "VIDEOGASTRODUODENOSCOPIA";
        } else {
            tituloTexto = tipo;
        }

        if (esTerapeutica) {
            tituloTexto += " TERAPÉUTICA";
        }


        Paragraph titulo = new Paragraph(
                tituloTexto,
                tituloInforme
        );
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(Chunk.NEWLINE);
        document.add(titulo);
        document.add(Chunk.NEWLINE);
        document.add(Chunk.NEWLINE);

        // ===== DATOS PACIENTE =====
        PdfPTable tablaPaciente = new PdfPTable(2);
        tablaPaciente.setWidthPercentage(100);
        tablaPaciente.setWidths(new float[]{3, 2});

        tablaPaciente.addCell(celdaTexto(
                "Nombre y Apellido: " + paciente.getNombre() + ", " + paciente.getApellido(),
                normal
        ));
        tablaPaciente.addCell(celdaTexto(
                "Edad: " + paciente.getEdad(),
                normal
        ));

        tablaPaciente.addCell(celdaTexto(
                "Obra Social: " + paciente.getObraSocial(),
                normal
        ));
        tablaPaciente.addCell(celdaTexto(
                "Fecha: " + estudio.getFecha(),
                normal
        ));

        document.add(tablaPaciente);
        document.add(Chunk.NEWLINE);
        document.add(new Paragraph("Motivo del Estudio: " + estudio.getMotivo(), normal));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph(
                "Instrumental: Videoendoscopio Olympus EXERA II CV-180",
                normal
        ));

        document.add(Chunk.NEWLINE);

        for (Map.Entry<String, String> entrada : informe.entrySet()) {
            String texto = entrada.getValue();
            if (texto == null || texto.trim().isEmpty()) continue;

            Paragraph p = new Paragraph();
            p.add(new Chunk(entrada.getKey() + ": ", subtitulo));
            p.add(new Chunk(texto, normal));
            document.add(p);
            document.add(Chunk.NEWLINE);
        }

        agregarFotos(document, imagenesSeleccionadas);

        document.close();

        return pdf;
    }

    private static PdfPCell celdaTexto(String texto, Font fuente) {
        PdfPCell c = new PdfPCell(new Phrase(texto, fuente));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(2);
        return c;
    }

    private static void agregarFotos(
            Document document,
            Map<File, Boolean> imagenesSeleccionadas
    ) throws Exception {

        if (imagenesSeleccionadas == null || imagenesSeleccionadas.isEmpty()) return;

        PdfPTable tabla = new PdfPTable(3);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(10);
        tabla.setKeepTogether(true);

        int columnas = 0;

        for (Map.Entry<File, Boolean> entry : imagenesSeleccionadas.entrySet()) {

            if (!entry.getValue()) continue;

            Image img = Image.getInstance(entry.getKey().getAbsolutePath());
            img.scaleToFit(180, 130);
            img.setAlignment(Image.ALIGN_CENTER);

            PdfPCell celda = new PdfPCell(img, true);
            celda.setBorder(Rectangle.NO_BORDER);
            celda.setPadding(5);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);

            tabla.addCell(celda);
            columnas++;
        }

        int resto = columnas % 3;
        if (resto != 0) {
            for (int i = 0; i < 3 - resto; i++) {
                PdfPCell vacia = new PdfPCell(new Phrase(""));
                vacia.setBorder(Rectangle.NO_BORDER);
                tabla.addCell(vacia);
            }
        }

        if (columnas > 0) {
            document.add(tabla);
        }
    }
}


