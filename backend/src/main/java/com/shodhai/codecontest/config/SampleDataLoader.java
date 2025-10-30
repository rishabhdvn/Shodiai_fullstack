package com.shodhai.codecontest.config;

import com.shodhai.codecontest.model.Contest;
import com.shodhai.codecontest.model.Problem;
import com.shodhai.codecontest.model.TestCase;
import com.shodhai.codecontest.model.User;
import com.shodhai.codecontest.repository.ContestRepository;
import com.shodhai.codecontest.repository.ProblemRepository;
import com.shodhai.codecontest.repository.TestCaseRepository;
import com.shodhai.codecontest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile({"default", "dev"})
public class SampleDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ContestRepository contestRepository;
    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;

    @Override
    public void run(String... args) {
        log.info("Loading sample data...");
        
        // Create sample users
        User user1 = userRepository.save(User.builder().username("student1").build());
        User user2 = userRepository.save(User.builder().username("student2").build());
        
        // Create a contest
        Contest contest = contestRepository.save(Contest.builder()
                .title("Algorithmic Challenge #1")
                .description("Welcome to our first coding contest. Solve these algorithmic challenges!")
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusHours(2))
                .build());
        
        // Create first problem
        Problem problem1 = Problem.builder()
                .title("Sum of Two Numbers")
                .description("Write a program that takes two integers as input and outputs their sum.\n\n" +
                        "Input Format:\n" +
                        "Two space-separated integers a and b.\n\n" +
                        "Output Format:\n" +
                        "A single integer representing the sum of a and b.")
                .contest(contest)
                .points(100)
                .timeLimit(2000)
                .memoryLimit(256)
                .build();
        problem1 = problemRepository.save(problem1);
        
        TestCase testCase1 = TestCase.builder()
                .problem(problem1)
                .input("2 3")
                .expectedOutput("5")
                .isPublic(true)
                .build();
        
        TestCase testCase2 = TestCase.builder()
                .problem(problem1)
                .input("0 0")
                .expectedOutput("0")
                .isPublic(true)
                .build();
        
        TestCase testCase3 = TestCase.builder()
                .problem(problem1)
                .input("-5 10")
                .expectedOutput("5")
                .isPublic(false)
                .build();
        
        testCaseRepository.saveAll(List.of(testCase1, testCase2, testCase3));
        
        // Create second problem
        Problem problem2 = Problem.builder()
                .title("FizzBuzz")
                .description("Write a program that prints the numbers from 1 to n. But for multiples of 3, print 'Fizz' " +
                        "instead of the number, and for multiples of 5, print 'Buzz'. For numbers which are multiples of both 3 and 5, " +
                        "print 'FizzBuzz'.\n\n" +
                        "Input Format:\n" +
                        "A single integer n (1 <= n <= 100).\n\n" +
                        "Output Format:\n" +
                        "n lines, each containing either a number or Fizz, Buzz, or FizzBuzz as described above.")
                .contest(contest)
                .points(200)
                .timeLimit(2000)
                .memoryLimit(256)
                .build();
        problem2 = problemRepository.save(problem2);
        
        TestCase testCase4 = TestCase.builder()
                .problem(problem2)
                .input("5")
                .expectedOutput("1\n2\nFizz\n4\nBuzz")
                .isPublic(true)
                .build();
        
        TestCase testCase5 = TestCase.builder()
                .problem(problem2)
                .input("15")
                .expectedOutput("1\n2\nFizz\n4\nBuzz\nFizz\n7\n8\nFizz\nBuzz\n11\nFizz\n13\n14\nFizzBuzz")
                .isPublic(false)
                .build();
        
        testCaseRepository.saveAll(List.of(testCase4, testCase5));
        
        log.info("Sample data loaded successfully!");
    }
}
