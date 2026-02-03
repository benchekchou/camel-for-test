package hamza.patient.net.testforcamel.camel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.support.processor.idempotent.MemoryIdempotentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileCopyRoute extends RouteBuilder {

    @Value("${app.input-dir:input}")
    private String inputDir;

    @Value("${app.output-dir:output}")
    private String outputDir;

    @Override
    public void configure() {
        from("direct:runFileJob")
                .routeId("file-to-json-job-route")
                .log("Début du job → Conversion File vers JSON")
                .pollEnrich("file:" + inputDir +
                        "?fileName=in.txt" +
                        "&noop=true" +
                        "&readLock=changed" +
                        "&readLockTimeout=5000")

                .convertBodyTo(String.class)
                .process(exchange -> {
                    String body = exchange.getIn().getBody(String.class).trim();
                    String[] parts = body.split("\\s+");

                    Employee emp = new Employee();
                    emp.setId(Integer.parseInt(parts[0]));
                    emp.setName(parts[1]);
                    emp.setSalary(Integer.parseInt(parts[2]));

                    exchange.getIn().setBody(emp);
                })
                .marshal().json()
                .setHeader("CamelFileName", constant("out.json"))
                .to("file:" + outputDir)
                .log("Conversion terminée avec succès → out.json");


        from("direct:copyFileDynamic")
                .routeId("file-copy-dynamic-route")
                .errorHandler(deadLetterChannel("log:camel-error?level=ERROR"))
                .process(exchange -> {
                    var msg = exchange.getMessage();
                    var sourceDir = msg.getHeader("sourceDir", inputDir, String.class);
                    var sourceFile = msg.getHeader("sourceFileName", "in.txt", String.class);
                    var targetDir = msg.getHeader("targetDir", outputDir, String.class);
                    var targetFile = msg.getHeader("targetFileName", sourceFile, String.class);
                    msg.setHeader("sourceDir", sourceDir);
                    msg.setHeader("sourceFileName", sourceFile);
                    msg.setHeader("targetDir", targetDir);
                    msg.setHeader("targetFileName", targetFile);
                })
                .log("Job dynamique: ${header.sourceDir}/${header.sourceFileName} -> ${header.targetDir}/${header.targetFileName}")
                .pollEnrich("file:${header.sourceDir}?fileName=${header.sourceFileName}&noop=true&readLock=changed&readLockTimeout=5000")
                .convertBodyTo(String.class)
                .setHeader("CamelFileName", simple("${header.targetFileName}"))
                .toD("file:${header.targetDir}")
                .log("Copie dynamique terminée: ${header.targetDir}/${header.CamelFileName}");


    }

}
