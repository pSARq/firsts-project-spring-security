package co.com.springsecurity.api.config.security.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;


/*Esta clase de configuracion no es necesaria, se puede agregar la logica directamente en JwtTokenProvider
* pero me parece que queda mas limpio y mejor separado. Ademas de que me permite cargar los objetos PrivateKey
* y PublicKey como beans y luego los puedo inyectar en otras partes asegurando que me quede una unica contraseña
* privada sin forma de que se me modifique cuando al app esta en ejecucion*/
@Configuration
public class JwtKeysConfig {
    @Value("${security.jwt.key-store.private-key}")
    private String privateKeyString;
    @Value("${security.jwt.key-store.public-key}")
    private String publicKeyString;

    private static final String BEGIN_PRIVATE_KEY = "-----BEGIN PRIVATE KEY-----";
    private static final String END_PRIVATE_KEY = "-----END PRIVATE KEY-----";
    private static final String BEGIN_PUBLIC_KEY = "-----BEGIN PUBLIC KEY-----";
    private static final String END_PUBLIC_KEY = "-----END PUBLIC KEY-----";
    private static final String RSA_ALGORITHM = "RSA";
    private static final String BLANK_SPACE_REGEX = "\\s";
    private static final String EMPTY_STRING = "";

    /*
//    No es necesario generar las claves RSA en cada inicio de la aplicación, pero asi obtuve las claves
//    que coloque en el application-yml
    @PostConstruct
    protected void init() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair keyPair = keyGen.generateKeyPair();
            this.privateKey = keyPair.getPrivate();
            this.publicKey = keyPair.getPublic();
            System.out.println("PRIVATE KEY:\n" + Base64.getEncoder().encodeToString(privateKey.getEncoded()));
            System.out.println("\nPUBLIC KEY:\n" + Base64.getEncoder().encodeToString(publicKey.getEncoded()));
        } catch (Exception e) {
            throw new RuntimeException("Error al cargar las claves RSA para JWT", e);
        }
    }*/

    @Bean
    public PrivateKey privateKey() throws NoSuchAlgorithmException, InvalidKeySpecException {
        String privateKeyContent = privateKeyString
                .replace(BEGIN_PRIVATE_KEY, EMPTY_STRING)
                .replace(END_PRIVATE_KEY, EMPTY_STRING)
                .replaceAll(BLANK_SPACE_REGEX, EMPTY_STRING);

        byte[] decoded = Base64.getDecoder().decode(privateKeyContent);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
        return keyFactory.generatePrivate(keySpec);
    }

    @Bean
    public PublicKey publicKey() throws NoSuchAlgorithmException, InvalidKeySpecException {
        String publicKeyContent = publicKeyString
                .replace(BEGIN_PUBLIC_KEY, EMPTY_STRING)
                .replace(END_PUBLIC_KEY, EMPTY_STRING)
                .replaceAll(BLANK_SPACE_REGEX, EMPTY_STRING);

        byte[] decoded = Base64.getDecoder().decode(publicKeyContent);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
        return keyFactory.generatePublic(keySpec);
    }
}
