package com.shodhai.codecontest.service.impl;

import com.shodhai.codecontest.model.Submission;
import com.shodhai.codecontest.model.TestCase;
import com.shodhai.codecontest.service.CodeExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class DockerCodeExecutionServiceImpl implements CodeExecutionService {

    @Value("${app.execution.temp-dir:/tmp/code-execution}")
    private String tempDir;
    
    @Value("${app.execution.timeout-seconds:5}")
    private int timeoutSeconds;

    @Override
    public void executeAndJudge(Submission submission, TestCase testCase) {
        try {
            String executionId = UUID.randomUUID().toString();
            String workDir = tempDir + "/" + executionId;
            
            // Create work directory
            Files.createDirectories(Paths.get(workDir));
            
            // Write code to file
            String codeFilePath = writeCodeToFile(workDir, submission);
            
            // Write input to file
            String inputFilePath = writeInputToFile(workDir, testCase);
            
            // Build Docker command based on language
            String dockerCommand = buildDockerCommand(submission.getLanguage(), codeFilePath, inputFilePath, workDir);
            
            // Execute Docker command
            ProcessBuilder processBuilder = new ProcessBuilder("/bin/bash", "-c", dockerCommand);
            processBuilder.redirectErrorStream(true);
            
            long startTime = System.currentTimeMillis();
            Process process = processBuilder.start();
            
            boolean completed = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            long endTime = System.currentTimeMillis();
            
            submission.setExecutionTime((int) (endTime - startTime));
            
            if (!completed) {
                process.destroyForcibly();
                submission.setStatus(Submission.SubmissionStatus.TIME_LIMIT_EXCEEDED);
                return;
            }
            
            int exitCode = process.exitValue();
            
            if (exitCode != 0) {
                submission.setStatus(Submission.SubmissionStatus.RUNTIME_ERROR);
                submission.setOutput(readOutput(workDir + "/stderr.txt"));
                return;
            }
            
            String actualOutput = readOutput(workDir + "/stdout.txt").trim();
            String expectedOutput = testCase.getExpectedOutput().trim();
            
            if (actualOutput.equals(expectedOutput)) {
                submission.setStatus(Submission.SubmissionStatus.ACCEPTED);
            } else {
                submission.setStatus(Submission.SubmissionStatus.WRONG_ANSWER);
            }
            
            submission.setOutput(actualOutput);
            
            // Cleanup
            cleanup(workDir);
            
        } catch (IOException | InterruptedException e) {
            log.error("Error executing code: {}", e.getMessage());
            submission.setStatus(Submission.SubmissionStatus.RUNTIME_ERROR);
            submission.setOutput("Internal error: " + e.getMessage());
        }
    }
    
    private String writeCodeToFile(String workDir, Submission submission) throws IOException {
        String extension = getFileExtension(submission.getLanguage());
        String codeFilePath = workDir + "/solution" + extension;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(codeFilePath))) {
            writer.write(submission.getCode());
        }
        
        return codeFilePath;
    }
    
    private String writeInputToFile(String workDir, TestCase testCase) throws IOException {
        String inputFilePath = workDir + "/input.txt";
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(inputFilePath))) {
            writer.write(testCase.getInput());
        }
        
        return inputFilePath;
    }
    
    private String buildDockerCommand(String language, String codeFilePath, String inputFilePath, String workDir) {
        // Base command with resource limits
        String baseCommand = "docker run --rm --network none --memory=256m --memory-swap=256m --cpus=0.5 " +
                "-v " + codeFilePath + ":/app/solution" + getFileExtension(language) + " " +
                "-v " + inputFilePath + ":/app/input.txt " +
                "-v " + workDir + ":/app/output ";
        
        switch (language.toLowerCase()) {
            case "java":
                return baseCommand + "openjdk:17-slim /bin/bash -c \"cd /app && " +
                        "javac solution.java && " +
                        "java -Xmx128m -Xss64m Solution < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt\"";
            case "python":
                return baseCommand + "python:3.9-slim /bin/bash -c \"cd /app && " +
                        "python solution.py < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt\"";
            case "javascript":
                return baseCommand + "node:16-slim /bin/bash -c \"cd /app && " +
                        "node solution.js < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt\"";
            case "c++":
                return baseCommand + "gcc:latest /bin/bash -c \"cd /app && " +
                        "g++ -std=c++17 -o solution solution.cpp && " +
                        "./solution < input.txt > /app/output/stdout.txt 2> /app/output/stderr.txt\"";
            default:
                throw new UnsupportedOperationException("Unsupported language: " + language);
        }
    }
    
    private String getFileExtension(String language) {
        switch (language.toLowerCase()) {
            case "java":
                return ".java";
            case "python":
                return ".py";
            case "javascript":
                return ".js";
            case "c++":
                return ".cpp";
            default:
                return ".txt";
        }
    }
    
    private String readOutput(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            return new String(Files.readAllBytes(path));
        }
        return "";
    }
    
    private void cleanup(String workDir) {
        try {
            Files.walk(Paths.get(workDir))
                    .map(Path::toFile)
                    .forEach(File::delete);
            Files.deleteIfExists(Paths.get(workDir));
        } catch (IOException e) {
            log.error("Error cleaning up work directory: {}", e.getMessage());
        }
    }
}
