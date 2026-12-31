package promo.bot.beedle_deals.infra.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.time.Duration;

/** Serves the admin panel, which the Maven build places in {@code classpath:/static}. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Vite puts a content hash in the name of these files, so they never change.
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());

        // Always revalidated, so that a new version of the panel shows up right away.
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(CacheControl.noCache())
                .resourceChain(false)
                .addResolver(new PanelResourceResolver());
    }

    /** Answers the panel's own routes, such as {@code /login}, with {@code index.html}. */
    private static class PanelResourceResolver extends PathResourceResolver {
        @Override
        protected Resource getResource(String path, Resource location) throws IOException {
            Resource file = super.getResource(path, location);
            if (file != null || !isPanelRoute(path)) {
                return file;
            }
            return super.getResource("index.html", location);
        }

        // Unknown API routes and missing files must stay a 404.
        private static boolean isPanelRoute(String path) {
            boolean api = path.equals("api") || path.startsWith("api/");
            boolean fileName = path.substring(path.lastIndexOf('/') + 1).contains(".");
            return !api && !fileName;
        }
    }
}
