package baas.exchange.v2.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = {
                "baas.exchange.v2.repository"
        },
        entityManagerFactoryRef = "exchangeFcyEntityManagerFactory",
        transactionManagerRef    = "exchangeFcyTransactionManager"
)
public class ExchangeFcyDataSourceConfig {

    @Autowired
    private JpaProperties jpaProperties;


    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.exchange-fcy")
    public DataSource exchangeFcyDataSource() {
        return DataSourceBuilder.create().build();
    }


    @Bean
    public LocalContainerEntityManagerFactoryBean exchangeFcyEntityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(exchangeFcyDataSource());
        em.setPackagesToScan(
                "baas.exchange.v2.domain"
        );
        em.setPersistenceUnitName("exchange-fcy");

        em.setPersistenceProviderClass(org.hibernate.jpa.HibernatePersistenceProvider.class);

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setDatabase(Database.MYSQL);
        vendorAdapter.setGenerateDdl(true);
        vendorAdapter.setShowSql(true);
        em.setJpaVendorAdapter(vendorAdapter);

        Map<String, String> props = new HashMap<>();
        props.put("hibernate.hbm2ddl.auto", "update");
        props.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
        props.put("hibernate.show_sql", "true");
        props.put("hibernate.format_sql", "true");
        props.put("hibernate.jdbc.time_zone", "UTC");
        em.setJpaPropertyMap(props);

        return em;
    }


    @Bean
    public PlatformTransactionManager exchangeFcyTransactionManager() {
        JpaTransactionManager txm = new JpaTransactionManager();
        txm.setEntityManagerFactory(exchangeFcyEntityManagerFactory().getObject());
        return txm;
    }
}
