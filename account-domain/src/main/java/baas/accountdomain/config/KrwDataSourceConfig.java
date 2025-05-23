package baas.accountdomain.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@Primary
@EnableTransactionManagement
@EnableJpaRepositories(
	basePackages = {
		"baas.accountdomain.repository.krw",
		"baas.accountdomain.repository.common"
	},
	entityManagerFactoryRef = "krwEntityManagerFactory",
	transactionManagerRef = "krwTransactionManager"
)
public class KrwDataSourceConfig {

	@Autowired
	private JpaProperties jpaProperties;

	@Bean
	@ConfigurationProperties(prefix = "spring.datasource.krw")
	public DataSource krwDataSource() {
		return DataSourceBuilder.create().build();
	}

	@Bean
	public LocalContainerEntityManagerFactoryBean krwEntityManagerFactory() {
		LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(krwDataSource());
		// 공통 엔티티와 KRW 전용 엔티티 패키지 모두 포함
		em.setPackagesToScan(
			"baas.accountdomain.entity.krw",    // KRW 전용
			"baas.accountdomain.entity.common",  // 공통 엔티티
			"baas.accountdomain.entity.policy",     // FCY 전용
			"baas.accountdomain.entity.product"
		);
		em.setPersistenceUnitName("krw");

		HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		vendorAdapter.setDatabase(Database.MYSQL);
		em.setJpaVendorAdapter(vendorAdapter);

		// application.yml의 JPA 설정을 가져와서 사용
		em.setJpaPropertyMap(jpaProperties.getProperties());

		return em;
	}

	@Bean
	@Primary
	public PlatformTransactionManager krwTransactionManager() {
		JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(krwEntityManagerFactory().getObject());
		return transactionManager;
	}
}
