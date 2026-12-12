package dev.sprintbridge.client;

import dev.sprintbridge.client.credits.CreditPixels;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.util.HexFormat;
import net.minecraft.client.MinecraftClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

final class CreditArtwork {
    private static final String CERTIFICATE = "521a87af6fab8e4671747789cdc7a1a377b71534092c50fe4d00231a148040b4";
    private static final Identifier IMAGE = new Identifier("sprintbridge", "signed_credit_card");
    private static boolean loaded, verified;

    private static InputStream resource(String name) throws IOException {
        var stream = CreditArtwork.class.getResourceAsStream("/dev/sprintbridge/credits/" + name);
        if (stream == null) throw new IOException("Missing credit signature material");
        return stream;
    }

    private static boolean verify(byte[] pixels) throws IOException, GeneralSecurityException {
        try (var certificate = resource("release.cer"); var signature = resource("notice.sig")) {
            var signer = CertificateFactory.getInstance("X.509").generateCertificate(certificate);
            byte[] fingerprint = MessageDigest.getInstance("SHA-256").digest(signer.getEncoded());
            if (!MessageDigest.isEqual(fingerprint, HexFormat.of().parseHex(CERTIFICATE))) return false;
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(signer.getPublicKey());
            verifier.update(pixels);
            return verifier.verify(signature.readAllBytes());
        }
    }

    static boolean available() {
        if (loaded) return verified;
        loaded = true;
        try {
            byte[] pixels = CreditPixels.assemble();
            if (!verify(pixels)) return false;
            var image = new NativeImage(CreditPixels.WIDTH, CreditPixels.HEIGHT, false);
            for (int i = 0; i < pixels.length; i++) {
                image.setColor(i % CreditPixels.WIDTH, i / CreditPixels.WIDTH, (pixels[i] << 24) | 0xffffff);
            }
            var texture = new NativeImageBackedTexture(image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(IMAGE, texture);
            verified = true;
        } catch (IOException | GeneralSecurityException | IllegalArgumentException | IndexOutOfBoundsException | java.nio.BufferUnderflowException | NoClassDefFoundError e) {
            org.apache.logging.log4j.LogManager.getLogger("SpeedTelly").warn("Could not verify the Speed Telly credits", e);
        }
        return verified;
    }

    private static void bind() {
        RenderSystem.setShader(net.minecraft.client.render.GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, IMAGE);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    static void drawHeading(MatrixStack m, int screenWidth, int y) {
        int width = CreditPixels.HEADING_WIDTH / 4;
        bind();
        DrawableHelper.drawTexture(m, (screenWidth - width) / 2, y, width, CreditPixels.HEADING_HEIGHT / 4, 0, 0,
                CreditPixels.HEADING_WIDTH, CreditPixels.HEADING_HEIGHT, CreditPixels.WIDTH, CreditPixels.HEIGHT);
    }

    static void draw(MatrixStack m, int centerX, int y, int width, int sourceY, int sourceHeight) {
        int height = Math.max(1, Math.round(width * sourceHeight / (float) CreditPixels.WIDTH));
        bind();
        DrawableHelper.drawTexture(m, centerX - width / 2, y, width, height, 0, sourceY,
                CreditPixels.WIDTH, sourceHeight, CreditPixels.WIDTH, CreditPixels.HEIGHT);
    }

    private CreditArtwork() {}
}
