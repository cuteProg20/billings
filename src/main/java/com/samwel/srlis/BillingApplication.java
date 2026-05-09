package com.samwel.srlis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

@SpringBootApplication(scanBasePackages = "com.samwel.srlis")
@EnableCaching
public class BillingApplication {

	public static void main(String[] args) {
        System.setProperty("jasper.reports.export.pdf.factory", "net.sf.jasperreports.engine.export.JRPdfExporter");
        SpringApplication.run(BillingApplication.class, args);
	}

}
