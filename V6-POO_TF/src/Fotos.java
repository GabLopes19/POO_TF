import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

// Guarda e carrega as fotos de avatar.
// Ao escolher uma foto, ela é copiada (em PNG, reduzida) para a pasta "fotos",
// assim a ficha continua com a imagem mesmo se o arquivo original for apagado.
public class Fotos {

    public static final String PASTA = "fotos";
    private static final int TAMANHO_MAXIMO = 600; // pixels do lado maior

    // Imagens já lidas do disco (evita reler a cada repintura)
    private static Map<String, BufferedImage> cache = new HashMap<>();

    private Fotos() {
    }

    // Copia a imagem escolhida para a pasta fotos e devolve o caminho relativo
    public static String importar(File origem) throws IOException {
        BufferedImage original = ImageIO.read(origem);
        if (original == null) {
            throw new IOException("O arquivo escolhido não é uma imagem válida (use PNG, JPG ou GIF).");
        }
        BufferedImage reduzida = reduzir(original);
        File pasta = new File(PASTA);
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta " + pasta.getAbsolutePath());
        }
        String nome = "foto-" + System.currentTimeMillis() + ".png";
        File destino = new File(pasta, nome);
        ImageIO.write(reduzida, "png", destino);
        String caminho = PASTA + "/" + nome;
        cache.put(caminho, reduzida);
        return caminho;
    }

    // Devolve a imagem ou null se não existir / não puder ser lida
    public static BufferedImage carregar(String caminho) {
        if (caminho == null || caminho.isEmpty()) {
            return null;
        }
        if (cache.containsKey(caminho)) {
            return cache.get(caminho);
        }
        BufferedImage imagem = null;
        try {
            File arquivo = new File(caminho);
            if (arquivo.exists()) {
                imagem = ImageIO.read(arquivo);
            }
        } catch (IOException e) {
            imagem = null;
        }
        cache.put(caminho, imagem);
        return imagem;
    }

    // Desenha a imagem preenchendo o retângulo inteiro (corta as sobras, sem distorcer)
    public static void desenharCobrindo(Graphics2D g2, BufferedImage img, int x, int y, int w, int h) {
        double escala = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
        int largura = (int) Math.ceil(img.getWidth() * escala);
        int altura = (int) Math.ceil(img.getHeight() * escala);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(img, x + (w - largura) / 2, y + (h - altura) / 2, largura, altura, null);
    }

    private static BufferedImage reduzir(BufferedImage original) {
        int maior = Math.max(original.getWidth(), original.getHeight());
        double escala = maior > TAMANHO_MAXIMO ? (double) TAMANHO_MAXIMO / maior : 1.0;
        int w = Math.max(1, (int) Math.round(original.getWidth() * escala));
        int h = Math.max(1, (int) Math.round(original.getHeight() * escala));
        BufferedImage nova = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = nova.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(original, 0, 0, w, h, null);
        g2.dispose();
        return nova;
    }
}
