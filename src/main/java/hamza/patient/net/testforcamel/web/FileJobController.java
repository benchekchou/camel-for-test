package hamza.patient.net.testforcamel.web;

import hamza.patient.net.testforcamel.jobs.FileProcessingJob;
import org.jobrunr.scheduling.JobScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class FileJobController {

    private final JobScheduler jobScheduler;
    private final FileProcessingJob fileProcessingJob;

    public FileJobController(JobScheduler jobScheduler, FileProcessingJob fileProcessingJob) {
        this.jobScheduler = jobScheduler;
        this.fileProcessingJob = fileProcessingJob;
    }

    @PostMapping("/copy-file")
    public ResponseEntity<Map<String, String>> enqueueCopy(@RequestBody FileJobRequest request) {
        String sourceDir = request.sourceDir == null || request.sourceDir.isBlank() ? "input" : request.sourceDir;
        String targetDir = request.targetDir == null || request.targetDir.isBlank() ? "output" : request.targetDir;
        String sourceFile = request.sourceFileName == null || request.sourceFileName.isBlank() ? "in.txt" : request.sourceFileName;
        String targetFile = request.targetFileName == null || request.targetFileName.isBlank() ? sourceFile : request.targetFileName;

        var jobId = jobScheduler.enqueue(() -> fileProcessingJob.copyFile(sourceDir, sourceFile, targetDir, targetFile));
        return ResponseEntity.ok(Map.of("jobId", jobId.asUUID().toString()));
    }

    public record FileJobRequest(String sourceDir, String sourceFileName, String targetDir, String targetFileName) {
    }
}
