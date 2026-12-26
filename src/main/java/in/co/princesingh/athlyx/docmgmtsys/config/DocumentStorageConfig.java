package in.co.princesingh.athlyx.docmgmtsys.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(DocumentStorageProperties.class)
public class DocumentStorageConfig {
}

//This makes Spring create: DocumentStorageProperties as a managed bean.
/*
STEP 5 — Why we're doing this instead of @Value

We could have written:

@Value("${docmgmtsys.storage-dir}")
private String storageDir;

But we're deliberately not doing that.

The document system will eventually have several configuration values, such as:

docmgmtsys.storage-dir=/opt/athlyx/documents
docmgmtsys.max-file-size=25MB
docmgmtsys.max-files-per-upload=10
docmgmtsys.allowed-extensions=pdf,jpg,jpeg,png,...

Instead of scattering:

@Value(...)
@Value(...)
@Value(...)
@Value(...)

through multiple classes, we'll have one configuration object.

Later:

DocumentStorageProperties

can contain all document-system-specific configuration.

That keeps the module clean.

 */