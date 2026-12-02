package uk.gov.hmcts.reform.pcqloader;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ApplicationContext;
import uk.gov.hmcts.reform.pcqloader.utils.PcqLoaderConstants;


@SpringBootApplication(scanBasePackages = "uk.gov.hmcts.reform")
@EnableConfigurationProperties
@EnableFeignClients(basePackages = {"uk.gov.hmcts.reform.pcq.commons"})
@Slf4j
public class PcqLoaderApplication implements ApplicationRunner {

    private final PcqLoaderComponent pcqLoaderComponent;

    @Autowired
    public PcqLoaderApplication(
        PcqLoaderComponent pcqLoaderComponent
    ) {
        this.pcqLoaderComponent = pcqLoaderComponent;
    }

    @Override
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    public void run(ApplicationArguments args) throws Exception {

        try {
            log.info("Starting the Pcq Loader job.");
            pcqLoaderComponent.execute();
            log.info("Completed the Pcq Loader job successfully.");
        } catch (Exception e) {
            //This specific message error has been added in Azure log to look for these traces in alert
            // query and create alert if pcq-loader throw any exception because of any reason.
            log.error("[{}] Error executing Pcq Loader : {} ",
                      PcqLoaderConstants.PCQ_LOADER_ERROR_MARKER, e.getMessage());
            //To have stack trace of this exception as we are catching the exception
            // stack trace will not be logged by azure
            log.error("Error executing Pcq Loader", e);
        }

    }

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(PcqLoaderApplication.class);
        SpringApplication.exit(context);
    }
}
