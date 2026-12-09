
package com.example.resume;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/analyze")
    public String analyze(
            @RequestParam("resume") MultipartFile resume,
            @RequestParam(value = "jobDescription", required = false)
            String jobDescription,
            @RequestParam(value = "jdFile", required = false)
            MultipartFile jdFile,
            Model model) {

        try {
            String resumeText = resumeService.extractText(resume);

            if (jdFile != null && !jdFile.isEmpty()) {
                jobDescription = resumeService.extractText(jdFile);
            }

            if (jobDescription == null || jobDescription.isBlank()) {
                model.addAttribute("error",
                        "Please provide a job description.");
                return "index";
            }

            String result = resumeService.analyzeResume(
                    resumeText, jobDescription);

            model.addAttribute("result", result);
            return "result";

        } catch (Exception e) {
            model.addAttribute("error",
                    "Analysis failed: " + e.getMessage());
            return "index";
        }
    }
}
