package de.unidue.inf.is.utils;

import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;

import java.io.File;
import java.io.IOException;

public class Freemarker {

    private final static Configuration CONFIGURATION;

    // template path

    private static final String templatePath = "./src/main/webapp/WEB-INF/";

    // Freemarker Configuration setUp
    // The Configuration instance is intended to be used as singleton!

    static {
        CONFIGURATION = new Configuration();

        // Specify the source where the template files come from. Here I set a
        // plain directory for it, but non-file-system sources are possible too:
        try {
            CONFIGURATION.setDirectoryForTemplateLoading(new File(templatePath));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Set the preferred charset template files are stored in. UTF-8 is
        // a good choice in most applications:
        CONFIGURATION.setDefaultEncoding("UTF-8");

        // Sets how errors will appear.
        // During web page *development* TemplateExceptionHandler.HTML_DEBUG_HANDLER is better.
        CONFIGURATION.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
    }

    public static Configuration getConfiguration() {
        return CONFIGURATION;
    }

}
