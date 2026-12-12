package ro.calitateaapei.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * D-007: stops the start before any bean exists when the profile or a required variable is missing,
 * and names it. A bare ${DB_URL} placeholder would only fail later, at the first connection,
 * without saying which variable is missing.
 */
@Component
public class RequiredSettings implements BeanFactoryPostProcessor, EnvironmentAware {

  private static final Set<String> PROFILES = Set.of("dev", "prod", "test");
  private static final List<String> ALWAYS = List.of("DB_URL", "DB_USER", "DB_PASSWORD");
  private static final List<String> DEV =
      List.of(
          "SEED_ABONAT_EMAIL", "SEED_ABONAT_PASSWORD", "SEED_ADMIN_EMAIL", "SEED_ADMIN_PASSWORD");
  private static final List<String> PROD =
      List.of(
          "SEED_ABONAT_EMAIL",
          "SEED_ABONAT_PASSWORD_HASH",
          "SEED_ADMIN_EMAIL",
          "SEED_ADMIN_PASSWORD_HASH");

  private Environment environment;

  @Override
  public void setEnvironment(Environment environment) {
    this.environment = environment;
  }

  @Override
  public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
    String[] active = environment.getActiveProfiles();
    if (active.length != 1 || !PROFILES.contains(active[0])) {
      throw new IllegalStateException(
          "Exactly one active profile is required: dev, prod, test (active: "
              + Arrays.toString(active)
              + ")");
    }
    List<String> required = new ArrayList<>(ALWAYS);
    switch (active[0]) {
      case "dev" -> required.addAll(DEV);
      case "prod" -> required.addAll(PROD);
      default -> {}
    }
    for (String name : required) {
      String value = environment.getProperty(name);
      if (value == null || value.isBlank()) {
        throw new IllegalStateException("Missing required environment variable " + name);
      }
    }
  }
}
