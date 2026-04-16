package com.nexusops.backend.modules.devops.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TerraformService {

    // 1. Inject AWS Credentials securely from application-secrets.yml
    @Value("${aws.accessKeyId}")
    private String awsAccessKey;

    @Value("${aws.secretAccessKey}")
    private String awsSecretKey;

    /**
     * Provisions an S3 bucket configured for static website hosting via Dockerized Terraform.
     * Returns the live AWS endpoint URL.
     */
    public String provisionAwsStaticSite(String tenantId, String projectName) {
        // Create a unique bucket name (AWS requires global uniqueness for S3)
        String uniqueBucketName = ("nexusops-" + tenantId + "-" + projectName + "-" + UUID.randomUUID().toString().substring(0, 8))
                .toLowerCase()
                .replaceAll("[^a-z0-9-]", "-");

        try {
            // 1. Set up a temporary workspace directory for this deployment on your local machine
            File workspace = new File(System.getProperty("java.io.tmpdir"), uniqueBucketName);
            if (!workspace.exists()) {
                workspace.mkdirs();
            }

            // 2. Generate the Terraform configuration (main.tf)
            generateTerraformFiles(workspace, uniqueBucketName);

            // 3. Execute Terraform Init via Docker
            System.out.println("[Terraform] Initializing workspace for " + projectName + "...");
            executeDockerTerraform(workspace.getAbsolutePath(), "init");

            // 4. Execute Terraform Apply via Docker
            System.out.println("[Terraform] Applying infrastructure for " + projectName + "...");
            executeDockerTerraform(workspace.getAbsolutePath(), "apply", "-auto-approve");

            // 5. Construct and return the expected S3 website endpoint
            String siteUrl = uniqueBucketName + ".s3-website-us-east-1.amazonaws.com";
            System.out.println("[Terraform] Success! Provisioned: " + siteUrl);

            return siteUrl;

        } catch (Exception e) {
            System.err.println("[Terraform] Deployment failed: " + e.getMessage());
            throw new RuntimeException("Failed to provision infrastructure", e);
        }
    }

    /**
     * Creates a basic main.tf file for an S3 static website.
     */
    private void generateTerraformFiles(File workspace, String bucketName) throws Exception {
        File mainTf = new File(workspace, "main.tf");
        try (FileWriter writer = new FileWriter(mainTf)) {
            writer.write("provider \"aws\" {\n");
            writer.write("  region = \"us-east-1\"\n");
            writer.write("}\n\n");

            writer.write("resource \"aws_s3_bucket\" \"site\" {\n");
            writer.write("  bucket = \"" + bucketName + "\"\n");
            writer.write("}\n\n");

            writer.write("resource \"aws_s3_bucket_website_configuration\" \"site_config\" {\n");
            writer.write("  bucket = aws_s3_bucket.site.id\n");
            writer.write("  index_document {\n");
            writer.write("    suffix = \"index.html\"\n");
            writer.write("  }\n");
            writer.write("}\n");
        }
    }

    /**
     * Executes Terraform commands inside a HashiCorp Docker container,
     * injecting AWS credentials securely without writing them to disk.
     */
    private String executeDockerTerraform(String workspacePath, String... terraformArgs) throws Exception {
        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("run");
        command.add("--rm"); // Delete container after it finishes

        // Mount the temporary workspace into the Docker container
        command.add("-v");
        command.add(workspacePath + ":/workspace");
        command.add("-w");
        command.add("/workspace");

        // Securely inject AWS keys into the container environment
        command.add("-e"); command.add("AWS_ACCESS_KEY_ID=" + awsAccessKey);
        command.add("-e"); command.add("AWS_SECRET_ACCESS_KEY=" + awsSecretKey);

        // Specify the Docker image
        command.add("hashicorp/terraform:latest");

        // Add the specific terraform commands (init, apply, etc.)
        command.addAll(List.of(terraformArgs));

        // Execute the process
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        // Capture the output so we can see what Terraform is doing in the IntelliJ console
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                System.out.println("  [TF-DOCKER] " + line);
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new Exception("Terraform command failed with exit code " + exitCode + "\n" + output);
        }

        return output.toString();
    }
}