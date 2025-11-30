package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Service.AIContainerAdviceService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AIContainerAdviceController {

    private final AIContainerAdviceService aiContainerAdviceService;

    @PostMapping(value = "/container-advice/{size}/{projectType}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getContainerAdvice(@PathVariable String size, @PathVariable String projectType) {

        String advice = aiContainerAdviceService.getContainerAdvice(size, projectType);
        return ResponseEntity.status(200).body(advice);
    }
}
