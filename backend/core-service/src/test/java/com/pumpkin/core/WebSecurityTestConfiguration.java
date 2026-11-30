package com.pumpkin.core;

import com.pumpkin.core.configuration.security.JwtConfiguration;
import com.pumpkin.core.configuration.security.SecurityConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@TestConfiguration(proxyBeanMethods = false)
@Import({ SecurityConfiguration.class, JwtConfiguration.class })
public class WebSecurityTestConfiguration {

}
