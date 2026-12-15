package org.springframework.boot.autoconfigure.context;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.BeanInstanceSupplier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link MessageSourceAutoConfiguration}.
 */
@Generated
public class MessageSourceAutoConfiguration__BeanDefinitions {
  /**
   * Get the bean definition for 'messageSourceAutoConfiguration'.
   */
  public static BeanDefinition getMessageSourceAutoConfigurationBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(MessageSourceAutoConfiguration.class);
    beanDefinition.setInstanceSupplier(MessageSourceAutoConfiguration::new);
    return beanDefinition;
  }

  /**
   * Get the bean instance supplier for 'resourceBasedMessageSourceConfigurer'.
   */
  private static BeanInstanceSupplier<ResourceBasedMessageSourceConfigurer> getResourceBasedMessageSourceConfigurerInstanceSupplier(
      ) {
    return BeanInstanceSupplier.<ResourceBasedMessageSourceConfigurer>forFactoryMethod(MessageSourceAutoConfiguration.class, "resourceBasedMessageSourceConfigurer", MessageSourceProperties.class)
            .withGenerator((registeredBean, args) -> registeredBean.getBeanFactory().getBean("org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration", MessageSourceAutoConfiguration.class).resourceBasedMessageSourceConfigurer(args.get(0)));
  }

  /**
   * Get the bean definition for 'resourceBasedMessageSourceConfigurer'.
   */
  public static BeanDefinition getResourceBasedMessageSourceConfigurerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(ResourceBasedMessageSourceConfigurer.class);
    beanDefinition.setFactoryBeanName("org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration");
    beanDefinition.setInstanceSupplier(getResourceBasedMessageSourceConfigurerInstanceSupplier());
    return beanDefinition;
  }
}
