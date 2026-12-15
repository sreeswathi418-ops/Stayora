package com.stayora;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link UserServiceApplication}.
 */
@Generated
public class UserServiceApplication__BeanDefinitions {
  /**
   * Get the bean definition for 'userServiceApplication'.
   */
  public static BeanDefinition getUserServiceApplicationBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(UserServiceApplication.class);
    beanDefinition.setInstanceSupplier(UserServiceApplication::new);
    return beanDefinition;
  }
}
