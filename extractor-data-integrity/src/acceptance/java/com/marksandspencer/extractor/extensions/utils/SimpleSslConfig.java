package com.marksandspencer.extractor.extensions.utils;

import com.github.dockerjava.api.exception.DockerClientException;
import com.github.dockerjava.core.SSLConfig;
import com.github.dockerjava.core.util.CertificateUtils;
import org.apache.http.ssl.SSLContextBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.Serializable;
import java.security.Security;
import javax.net.ssl.SSLContext;

public class SimpleSslConfig implements SSLConfig, Serializable {

    private static final long serialVersionUID = 741508173896717213L;

    private static final String PROPERTY_HTTPS_PROTOCOL = "https.protocols";

    private final String keypem;

    private final String certpem;

    private final String capem;

    public SimpleSslConfig(String keypem, String certpem, String capem) {
        this.keypem = keypem;
        this.certpem = certpem;
        this.capem = capem;
    }

    @Override
    public SSLContext getSSLContext() {
        try {
            Security.addProvider(new BouncyCastleProvider());

            // properties acrobatics not needed for java > 1.6
            String httpProtocols = System.getProperty(PROPERTY_HTTPS_PROTOCOL);
            System.setProperty(PROPERTY_HTTPS_PROTOCOL, "TLSv1");
            SSLContextBuilder sslContextBuilder = new SSLContextBuilder();
            if (httpProtocols != null) {
                System.setProperty(PROPERTY_HTTPS_PROTOCOL, httpProtocols);
            }
            sslContextBuilder.loadKeyMaterial(CertificateUtils.createKeyStore(keypem, certpem), "docker".toCharArray());
            sslContextBuilder.loadTrustMaterial(CertificateUtils.createTrustStore(capem), null);

            return sslContextBuilder.build();
        } catch (Exception e) {
            throw new DockerClientException(e.getMessage(), e);
        }
    }

}
