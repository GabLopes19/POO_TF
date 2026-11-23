import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;

// Gera a ficha como documento do Word (.docx), que também abre no Google Docs.
// Um .docx é um arquivo ZIP com alguns arquivos XML dentro; aqui criamos
// apenas os três obrigatórios, usando só a biblioteca padrão do Java.
public class ExportadorDocx {

    // Largura útil da página A4 com margens de 2 cm, em "twips" (1/20 de ponto)
    private static final int LARGURA_UTIL = 9638;

    private ExportadorDocx() {
    }

    public static void exportar(Personagem p, File arquivo) throws IOException {
        byte[] foto = fotoQuadradaPng(p);   // null se o personagem não tem foto
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(arquivo))) {
            adicionar(zip, "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                    + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                    + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                    + "<Default Extension=\"png\" ContentType=\"image/png\"/>"
                    + "<Override PartName=\"/word/document.xml\" "
                    + "ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>"
                    + "</Types>");
            adicionar(zip, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" "
                    + "Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" "
                    + "Target=\"word/document.xml\"/>"
                    + "</Relationships>");
            adicionar(zip, "word/document.xml", documento(p, foto != null));
            if (foto != null) {
                // A imagem vai dentro do .docx e o documento aponta para ela pelo id "rIdFoto"
                adicionar(zip, "word/_rels/document.xml.rels",
                        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                        + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                        + "<Relationship Id=\"rIdFoto\" "
                        + "Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/image\" "
                        + "Target=\"media/foto.png\"/>"
                        + "</Relationships>");
                zip.putNextEntry(new ZipEntry("word/media/foto.png"));
                zip.write(foto);
                zip.closeEntry();
            }
        }
    }

    // Recorta a foto em quadrado e converte para PNG (bytes); null se não houver foto
    private static byte[] fotoQuadradaPng(Personagem p) throws IOException {
        BufferedImage original = Fotos.carregar(p.getFoto());
        if (original == null) {
            return null;
        }
        BufferedImage quadrada = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = quadrada.createGraphics();
        Fotos.desenharCobrindo(g2, original, 0, 0, 300, 300);
        g2.dispose();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(quadrada, "png", bytes);
        return bytes.toByteArray();
    }

    private static void adicionar(ZipOutputStream zip, String nome, String conteudo) throws IOException {
        zip.putNextEntry(new ZipEntry(nome));
        zip.write(conteudo.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    // ---------- Conteúdo do documento ----------

    private static String documento(Personagem p, boolean comFoto) {
        String cor = hex(Tema.corDaClasse(p.getTipo()));
        StringBuilder d = new StringBuilder();
        d.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        d.append("<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\" "
                + "xmlns:wp=\"http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing\" "
                + "xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\" "
                + "xmlns:pic=\"http://schemas.openxmlformats.org/drawingml/2006/picture\"><w:body>");

        if (comFoto) {
            d.append("<w:p><w:pPr><w:spacing w:after=\"120\"/></w:pPr>").append(imagem(3.2)).append("</w:p>");
        }
        d.append(paragrafo(p.getNome(), 40, true, cor, false));
        d.append(paragrafo(p.getTipo() + "  ·  " + p.getRaca() + "  ·  Nível " + p.getNivel(), 22, false, "6E6E7D", false));

        // Atributos
        d.append(titulo("Atributos", cor));
        int quarto = LARGURA_UTIL / 4;
        int[] larguras4 = {quarto, quarto, quarto, quarto};
        d.append(inicioTabela(larguras4));
        d.append(linha(new String[] {"FORÇA", "INTELIGÊNCIA", "DEFESA", "DESTREZA"}, larguras4, cor, "FFFFFF", true, true));
        d.append(linha(new String[] {String.valueOf(p.getForca()), String.valueOf(p.getInteligencia()),
                String.valueOf(p.getDefesa()), String.valueOf(p.getDestreza())}, larguras4, null, "1E1E28", true, true, 32));
        d.append("</w:tbl>");

        // PV e Mana
        d.append(titulo("Pontos de vida e mana", cor));
        int[] larguras3 = {1800, 1800, LARGURA_UTIL - 3600};
        d.append(inicioTabela(larguras3));
        d.append(linha(new String[] {"RECURSO", "ATUAL / MÁXIMO", "CÁLCULO"}, larguras3, "F4F4F8", "6E6E7D", true, false));
        d.append(linha(new String[] {"PV", p.getVidaAtual() + " / " + p.getVidaMaxima(), p.getFormulaVida()},
                larguras3, null, "1E1E28", false, false));
        d.append(linha(new String[] {"Mana", p.getManaAtual() + " / " + p.getManaMaxima(), p.getFormulaMana()},
                larguras3, null, "1E1E28", false, false));
        d.append("</w:tbl>");

        // Ações
        d.append(titulo("Ações", cor));
        List<Acao> acoes = p.getAcoes();
        if (acoes.isEmpty()) {
            d.append(paragrafo("Nenhuma ação cadastrada.", 20, false, "6E6E7D", true));
        } else {
            int[] largurasAcao = {2400, 1700, 1100, LARGURA_UTIL - 5200};
            d.append(inicioTabela(largurasAcao));
            d.append(linha(new String[] {"AÇÃO", "DANO", "CUSTO", "DESCRIÇÃO"}, largurasAcao, cor, "FFFFFF", true, false));
            for (Acao a : acoes) {
                d.append(linha(new String[] {a.getNome(), a.getDano(),
                        a.getCustoMana() == 0 ? "Grátis" : a.getCustoMana() + " mana", a.getDescricao()},
                        largurasAcao, null, "1E1E28", false, false));
            }
            d.append("</w:tbl>");
        }

        // Inventário
        d.append(titulo("Inventário", cor));
        List<Item> itens = p.getInventario().getItens();
        d.append(paragrafo("Capacidade: " + itens.size() + " de " + p.getCapacidadeInventario()
                + " espaços (" + Personagem.CAPACIDADE_BASE + " base + " + p.getForca() + " FOR)",
                20, false, "6E6E7D", false));
        if (itens.isEmpty()) {
            d.append(paragrafo("Nenhum item.", 20, false, "6E6E7D", true));
        } else {
            int[] largurasInv = {2600, LARGURA_UTIL - 4600, 2000};
            d.append(inicioTabela(largurasInv));
            d.append(linha(new String[] {"ITEM", "DESCRIÇÃO", "VALOR"}, largurasInv, "F4F4F8", "6E6E7D", true, false));
            for (Item item : itens) {
                d.append(linha(new String[] {item.getNome(), item.getDescricao(), item.getValor() + " moedas"},
                        largurasInv, null, "1E1E28", false, false));
            }
            d.append(linha(new String[] {"Total", "", p.getInventario().getValorTotal() + " moedas"},
                    largurasInv, "F4F4F8", "1E1E28", true, false));
            d.append("</w:tbl>");
        }

        d.append(paragrafo("Gerado pelo Fichário de RPG — Trabalho Final de POO", 16, false, "9A9AA8", false));

        // Página A4 com margens de 2 cm (1134 twips)
        d.append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/>"
                + "<w:pgMar w:top=\"1134\" w:right=\"1134\" w:bottom=\"1134\" w:left=\"1134\" "
                + "w:header=\"709\" w:footer=\"709\" w:gutter=\"0\"/></w:sectPr>");
        d.append("</w:body></w:document>");
        return d.toString();
    }

    // ---------- Pedaços de XML ----------

    // tamanho em meios-pontos (22 = 11 pt)
    private static String paragrafo(String texto, int tamanho, boolean negrito, String cor, boolean italico) {
        return "<w:p><w:pPr><w:spacing w:after=\"80\"/></w:pPr>" + trecho(texto, tamanho, negrito, cor, italico) + "</w:p>";
    }

    private static String trecho(String texto, int tamanho, boolean negrito, String cor, boolean italico) {
        return "<w:r><w:rPr><w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\" w:cs=\"Calibri\"/>"
                + (negrito ? "<w:b/>" : "") + (italico ? "<w:i/>" : "")
                + "<w:color w:val=\"" + cor + "\"/><w:sz w:val=\"" + tamanho + "\"/></w:rPr>"
                + "<w:t xml:space=\"preserve\">" + escapar(texto) + "</w:t></w:r>";
    }

    // Título de seção com uma linha colorida embaixo
    private static String titulo(String texto, String cor) {
        return "<w:p><w:pPr><w:spacing w:before=\"280\" w:after=\"120\"/>"
                + "<w:pBdr><w:bottom w:val=\"single\" w:sz=\"8\" w:space=\"2\" w:color=\"" + cor + "\"/></w:pBdr></w:pPr>"
                + trecho(texto.toUpperCase(), 24, true, cor, false) + "</w:p>";
    }

    private static String inicioTabela(int[] larguras) {
        StringBuilder t = new StringBuilder("<w:tbl><w:tblPr><w:tblW w:w=\"" + LARGURA_UTIL + "\" w:type=\"dxa\"/>"
                + "<w:tblBorders>"
                + "<w:top w:val=\"single\" w:sz=\"4\" w:color=\"D7D7E1\"/>"
                + "<w:left w:val=\"single\" w:sz=\"4\" w:color=\"D7D7E1\"/>"
                + "<w:bottom w:val=\"single\" w:sz=\"4\" w:color=\"D7D7E1\"/>"
                + "<w:right w:val=\"single\" w:sz=\"4\" w:color=\"D7D7E1\"/>"
                + "<w:insideH w:val=\"single\" w:sz=\"4\" w:color=\"D7D7E1\"/>"
                + "<w:insideV w:val=\"single\" w:sz=\"4\" w:color=\"D7D7E1\"/>"
                + "</w:tblBorders><w:tblLayout w:type=\"fixed\"/>"
                + "<w:tblCellMar><w:top w:w=\"60\" w:type=\"dxa\"/><w:left w:w=\"100\" w:type=\"dxa\"/>"
                + "<w:bottom w:w=\"60\" w:type=\"dxa\"/><w:right w:w=\"100\" w:type=\"dxa\"/></w:tblCellMar>"
                + "</w:tblPr><w:tblGrid>");
        for (int largura : larguras) {
            t.append("<w:gridCol w:w=\"").append(largura).append("\"/>");
        }
        t.append("</w:tblGrid>");
        return t.toString();
    }

    private static String linha(String[] textos, int[] larguras, String fundo, String corTexto,
                                boolean negrito, boolean centralizar) {
        return linha(textos, larguras, fundo, corTexto, negrito, centralizar, 20);
    }

    private static String linha(String[] textos, int[] larguras, String fundo, String corTexto,
                                boolean negrito, boolean centralizar, int tamanho) {
        StringBuilder r = new StringBuilder("<w:tr>");
        for (int i = 0; i < textos.length; i++) {
            r.append("<w:tc><w:tcPr><w:tcW w:w=\"").append(larguras[i]).append("\" w:type=\"dxa\"/>");
            if (fundo != null) {
                r.append("<w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"").append(fundo).append("\"/>");
            }
            r.append("</w:tcPr><w:p><w:pPr><w:spacing w:after=\"0\"/>");
            if (centralizar) {
                r.append("<w:jc w:val=\"center\"/>");
            }
            r.append("</w:pPr>").append(trecho(textos[i], tamanho, negrito, corTexto, false)).append("</w:p></w:tc>");
        }
        r.append("</w:tr>");
        return r.toString();
    }

    // Imagem embutida (id rIdFoto) com o lado em centímetros; 1 cm = 360000 EMU
    private static String imagem(double ladoCm) {
        long emu = Math.round(ladoCm * 360000);
        return "<w:r><w:drawing><wp:inline distT=\"0\" distB=\"0\" distL=\"0\" distR=\"0\">"
                + "<wp:extent cx=\"" + emu + "\" cy=\"" + emu + "\"/>"
                + "<wp:docPr id=\"1\" name=\"Foto do personagem\"/>"
                + "<a:graphic><a:graphicData uri=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">"
                + "<pic:pic><pic:nvPicPr><pic:cNvPr id=\"1\" name=\"foto.png\"/><pic:cNvPicPr/></pic:nvPicPr>"
                + "<pic:blipFill><a:blip r:embed=\"rIdFoto\"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>"
                + "<pic:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"" + emu + "\" cy=\"" + emu + "\"/></a:xfrm>"
                + "<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom></pic:spPr></pic:pic>"
                + "</a:graphicData></a:graphic></wp:inline></w:drawing></w:r>";
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String hex(Color c) {
        return String.format("%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
}
