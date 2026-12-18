package gov.nysenate.openleg.config;

import gov.nysenate.openleg.api.ApiErrorResolver;
import gov.nysenate.openleg.api.ApiPathContentNegotiationStrategy;
import gov.nysenate.openleg.common.util.AsciiArt;
import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.ResourceHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.support.AllEncompassingFormHttpMessageConverter;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.http.converter.xml.SourceHttpMessageConverter;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableWebMvc
@EnableAsync
@EnableScheduling
@ComponentScan("gov.nysenate.openleg")
@Import({DatabaseConfig.class, SecurityConfig.class, ApplicationConfig.class})
public class WebApplicationConfig implements WebMvcConfigurer {
    private static final Logger logger = LoggerFactory.getLogger(WebApplicationConfig.class);
    private static final String resourceLocation = "/static/";
    private static final int CACHE_PERIOD = 64000;

    private final ApplicationConfig appConfig;

    @Autowired
    public WebApplicationConfig(ApplicationConfig appConfig) {
        this.appConfig = appConfig;
    }

    @PostConstruct
    public void init() {
        logger.info("{}", AsciiArt.OPENLEG_LOGO.getText().replace("DATE", LocalDateTime.now().toString()));
    }

    /** Sets paths that should not be intercepted by a controller. */
    @Override
    public void addResourceHandlers(@Nonnull ResourceHandlerRegistry registry) {
        // The generated HTML contains content-hashed asset URLs and must be fetched on each navigation
        // so clients learn about new bundles immediately after a deployment.
        registry.addResourceHandler("/static/dist/*.html")
                .addResourceLocations(resourceLocation + "dist/")
                .setCacheControl(CacheControl.noStore());

        // Content-hashed build assets are immutable and can be cached indefinitely.
        registry.addResourceHandler("/static/dist/**")
                .addResourceLocations(resourceLocation + "dist/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());

        for (String filename : List.of(resourceLocation + "**", "/robots.txt", "/llms.txt", "/favicon.ico", "/apple-touch-icon.png",
                "/apple-touch-icon-precomposed.png", "/apple-touch-icon-120x120-precomposed.png",
                "/apple-touch-icon-152x152-precomposed.png", "/.well-known/gpc.json")) {
            logger.info("Registering resource path {} under {}", filename, resourceLocation);
            registry.addResourceHandler(filename).addResourceLocations(resourceLocation).setCachePeriod(CACHE_PERIOD);
        }
    }

    /**
     * This view resolver will map view names returned from the controllers to jsp files stored in the
     * configured 'prefix' url.
     */
    @Bean(name = "viewResolver")
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/WEB-INF/views/");
        viewResolver.setSuffix(".jsp");
        return viewResolver;
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter();
        stringConverter.setWriteAcceptCharset(false);
        converters.add(new ByteArrayHttpMessageConverter());
        converters.add(stringConverter);
        converters.add(new ResourceHttpMessageConverter());
        converters.add(new SourceHttpMessageConverter<>());
        converters.add(new AllEncompassingFormHttpMessageConverter());
        converters.add(new Jaxb2RootElementHttpMessageConverter());
        converters.add(jackson2Converter());
    }

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.strategies(List.of(new ApiPathContentNegotiationStrategy()));
    }

    /** Error responses for /api/3 requests no endpoint can take; see {@link ApiErrorResolver}. */
    @Bean
    public ApiErrorResolver apiErrorResolver() {
        return new ApiErrorResolver(jackson2Converter());
    }

    @Bean
    public MappingJackson2HttpMessageConverter jackson2Converter() {
        var converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(appConfig.objectMapper());
        return converter;
    }
}
