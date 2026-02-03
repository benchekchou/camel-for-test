package hamza.patient.net.testforcamel.jobs;



import org.jobrunr.scheduling.JobScheduler;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobSchedulerConfig {


    @Bean
    public ApplicationRunner runOnceAtStartup(JobScheduler jobScheduler, FileProcessingJob job) {
        return (ApplicationArguments args) -> jobScheduler.enqueue(job::processFile);
    }


}


