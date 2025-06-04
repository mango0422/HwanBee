package baas.deposit.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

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

import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
	basePackages = "baas.deposit.repository",
	entityManagerFactoryRef = "depositEntityManagerFactory",
	transactionManagerRef = "depositTransactionManager"
)
public class DepositDataSourceConfig {

	@Bean(name = "depositDataSource")
	@ConfigurationProperties(prefix = "baas.deposit.database")
	public DataSource depositDataSource() {
		return DataSourceBuilder.create().build();
	}

	@Bean(name = "depositEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean depositEntityManagerFactory() {
		LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(depositDataSource());
		em.setPackagesToScan("baas.deposit.entity");
		em.setPersistenceUnitName("deposit");

		// Hibernate JPA Vendor Adapter 설정
		HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		vendorAdapter.setDatabase(Database.MYSQL);
		vendorAdapter.setGenerateDdl(true);
		vendorAdapter.setShowSql(true);
		em.setJpaVendorAdapter(vendorAdapter);

		// JPA Properties 설정
		Map<String, Object> jpaProperties = new HashMap<>();
		jpaProperties.put("hibernate.hbm2ddl.auto", "update");
		jpaProperties.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
		jpaProperties.put("hibernate.show_sql", "true");
		jpaProperties.put("hibernate.format_sql", "true");
		jpaProperties.put("hibernate.jdbc.time_zone", "UTC");
		jpaProperties.put("hibernate.physical_naming_strategy",
			"org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");

		em.setJpaPropertyMap(jpaProperties);

		return em;
	}

	@Bean(name = "depositTransactionManager")
	public PlatformTransactionManager depositTransactionManager(
		EntityManagerFactory depositEntityManagerFactory) {
		return new JpaTransactionManager(depositEntityManagerFactory);
	}
}
