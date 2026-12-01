package com.example.emissionsCalculator.service.scientific;

import com.example.emissionsCalculator.entity.user.User;
import com.example.emissionsCalculator.dto.scientific.ScientificRuleResponseDTO;
import com.example.emissionsCalculator.entity.scientific.generalPollution.ScientificRule;
import com.example.emissionsCalculator.entity.user.User;
import com.example.emissionsCalculator.repository.scientific.generalPollution.ScientificRuleRepository;
import com.example.emissionsCalculator.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScientificRuleService {

    private final ScientificRuleRepository ruleRepository;
    private final UserRepository userRepository;

    @Transactional
    public int processCsvAndPdfUpload(MultipartFile csvFile, MultipartFile pdfFile) {
        // 1. Prior security validation of the file types
        validateFilesSecurity(csvFile, pdfFile);

        // Identifying the current authenticated user to associate authorship
        String currentUsername = getCurrentUsername();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in the database."));

        int count = 0;
        try {
            byte[] pdfBytes = (pdfFile != null && !pdfFile.isEmpty()) ? pdfFile.getBytes() : null;
            String pdfName = (pdfFile != null) ? pdfFile.getOriginalFilename() : null;

            try (BufferedReader br = new BufferedReader(new InputStreamReader(csvFile.getInputStream(), StandardCharsets.UTF_8))) {
                String line = br.readLine(); // Reads and ignores the header
                if (line == null) return 0;

                while ((line = br.readLine()) != null) {
                    String[] cols = line.split("[,;]", -1);
                    if (cols.length < 7) continue;

                    String ruleId = cols[0].trim();
                    String mvelFormula = cols[5].trim();

                    // 2. Rigorous validation of hostile code in the MVEL formula
                    validateMvelFormulaSafety(mvelFormula);

                    ScientificRule rule = ruleRepository.findByRuleId(ruleId).orElse(new ScientificRule());
                    rule.setRuleId(ruleId);
                    rule.setRuleName(cols[1].trim());
                    rule.setArticleName(cols[2].trim());
                    rule.setTargetPollutant(cols[3].trim());
                    rule.setInputVariables(cols[4].trim());
                    rule.setMvelFormula(mvelFormula);
                    rule.setUnitOfMeasure(cols[6].trim());

                    if (cols.length > 7) {
                        rule.setDescription(cols[7].trim());
                    }

                    if (pdfBytes != null) {
                        rule.setPdfContent(pdfBytes);
                        rule.setPdfFileName(pdfName);
                    }

                    // Associates the user who created the record
                    rule.setCreatedBy(currentUser);

                    ruleRepository.save(rule);
                    count++;
                }
            }
            log.info("✅ Sucesso: {} scientific rules validadas e imported com security by '{}'!", count, currentUsername);
            return count;

        } catch (SecurityException se) {
            log.error("🚨 SECURITY ALERT: Attempted upload of hostile content detected: {}", se.getMessage());
            throw se;
        } catch (Exception e) {
            log.error("❌ Error while processing ficheiros scientific: {}", e.getMessage(), e);
            throw new RuntimeException("Failure importing rules: " + e.getMessage());
        }
    }

    @Transactional
    public void deleteRule(Long id) {
        ScientificRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scientific rule not found com ID: " + id));

        String currentUsername = getCurrentUsername();
        boolean isAdmin = isAdminUser();

        // Golden Rule of Ownership: ADMIN can delete any record. USER can only delete what they created themselves.
        if (!isAdmin) {
            if (rule.getCreatedBy() == null || !rule.getCreatedBy().getUsername().equals(currentUsername)) {
                throw new SecurityException("Access denied: you only have permission to delete rules or articles you created yourself.");
            }
        }

        ruleRepository.delete(rule);
        log.info("🗑️ Scientific rule ID {} deleted successfully by '{}' (Admin: {})", id, currentUsername, isAdmin);
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("No authenticated user found in the session.");
        }
        return authentication.getName();
    }

    private boolean isAdminUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private void validateFilesSecurity(MultipartFile csvFile, MultipartFile pdfFile) {
        if (csvFile == null || csvFile.isEmpty()) {
            throw new IllegalArgumentException("The CSV rules file is required.");
        }

        String csvName = csvFile.getOriginalFilename();
        if (csvName == null || (!csvName.toLowerCase().endsWith(".csv") && !csvName.toLowerCase().endsWith(".txt"))) {
            throw new SecurityException("Invalid file format. Only .csv files are allowed.");
        }

        if (pdfFile != null && !pdfFile.isEmpty()) {
            String pdfName = pdfFile.getOriginalFilename();
            if (pdfName == null || !pdfName.toLowerCase().endsWith(".pdf")) {
                throw new SecurityException("Invalid article format. Only .pdf files are allowed.");
            }
        }
    }

    private void validateMvelFormulaSafety(String formula) {
        if (formula == null || formula.isBlank()) {
            throw new IllegalArgumentException("The MVEL formula cannot be empty.");
        }

        String lowerFormula = formula.toLowerCase();

        List<String> dangerousKeywords = List.of(
                "runtime", "processbuilder", "system", "class",
                "constructor", "eval", "exec", "file", "thread", "reflect"
        );

        for (String keyword : dangerousKeywords) {
            if (lowerFormula.contains(keyword)) {
                throw new SecurityException("The MVEL expression contains the restricted/potentially hostile term: '" + keyword + "'");
            }
        }
    }

    @Transactional(readOnly = true)
    public List<ScientificRuleResponseDTO> getAllRules() {
        return ruleRepository.findAll().stream()
                .map(rule -> new ScientificRuleResponseDTO(
                        rule.getId(),
                        rule.getRuleId(),
                        rule.getRuleName(),
                        rule.getArticleName(),
                        rule.getPdfFileName(),
                        rule.getPdfContent() != null && rule.getPdfContent().length > 0,
                        rule.getTargetPollutant(),
                        rule.getInputVariables(),
                        rule.getMvelFormula(),
                        rule.getUnitOfMeasure(),
                        rule.getDescription(),
                        rule.getCreatedAt()
                ))
                .toList();
    }
}