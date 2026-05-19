package mk.ukim.finki.wp.guesscodeproject.model;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "code_challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeChallenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 50)
    private String language;

    @Column(nullable = false, length = 20)
    private String difficulty;

    @Column(name = "buggy_code", nullable = false, columnDefinition = "TEXT")
    private String buggyCode;

    @Column(name = "fixed_code", nullable = false, columnDefinition = "TEXT")
    private String fixedCode;

    @Column(name = "bug_description", nullable = false, columnDefinition = "TEXT")
    private String bugDescription;

    @Column(name = "bug_line")
    private Integer bugLine;

    @Column(name = "hint1", length = 500)
    private String hint1;

    @Column(name = "hint2", length = 500)
    private String hint2;

    @Column(name = "hint3", length = 500)
    private String hint3;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "scheduled_date", unique = true)
    private LocalDate scheduledDate;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Returns the total number of lines in the buggy code
     */
    public int getTotalLines() {
        if (buggyCode == null) return 0;
        return buggyCode.split("\n").length;
    }

    /**
     * Returns the buggy code as a numbered list for display
     */
    public String[] getBuggyCodeLines() {
        if (buggyCode == null) return new String[0];
        return buggyCode.split("\n");
    }
}