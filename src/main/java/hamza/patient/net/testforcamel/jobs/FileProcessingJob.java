package hamza.patient.net.testforcamel.jobs;

import org.apache.camel.ProducerTemplate;
import org.jobrunr.jobs.annotations.Job;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FileProcessingJob {

    private final ProducerTemplate producerTemplate;

    public FileProcessingJob(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }

    @Job(name = "Process input/in.txt -> output/out.txt")
    public void processFile() {

        producerTemplate.sendBody("direct:runFileJob", null);
    }

    @Job(name = "Copie de fichier Camel (paramétrable)")
    public void copyFile(String sourceDir, String sourceFileName, String targetDir, String targetFileName) {
        Map<String, Object> headers = Map.of(
                "sourceDir", sourceDir,
                "sourceFileName", sourceFileName,
                "targetDir", targetDir,
                "targetFileName", targetFileName
        );
        producerTemplate.requestBodyAndHeaders("direct:copyFileDynamic", null, headers, Object.class);
    }
}
