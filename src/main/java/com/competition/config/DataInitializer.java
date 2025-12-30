package com.competition.config;

import com.competition.entity.*;
import com.competition.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * DataInitializer - Populates the database with sample data on startup
 * 
 * This class runs automatically when the application starts.
 * Creates sample users, tracks, competitions, questions, and posts
 * for testing and demonstration purposes.
 * 
 * @author Competition Platform Team
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TrackRepository trackRepository;
    private final CompetitionRepository competitionRepository;
    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final PostRepository postRepository;

    @Autowired
    public DataInitializer(UserRepository userRepository,
                           TrackRepository trackRepository,
                           CompetitionRepository competitionRepository,
                           QuestionRepository questionRepository,
                           OptionRepository optionRepository,
                           PostRepository postRepository) {
        this.userRepository = userRepository;
        this.trackRepository = trackRepository;
        this.competitionRepository = competitionRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.postRepository = postRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Initializing sample data...");

        // Create sample users
        User user1 = new User("mahmoud", "mahmoud", "Software developer passionate about learning");
        User user2 = new User("amro", "amro", "Data scientist and ML enthusiast");
        User user3 = new User("hi", "hi", "Full stack developer");
        
        userRepository.save(user1);
        userRepository.save(user2);
        userRepository.save(user3);

        // Set up follow relationships
        user1.follow(user2);
        user2.follow(user1);
        user2.follow(user3);
        userRepository.save(user1);
        userRepository.save(user2);

        // Create tracks
        Track programmingTrack = new Track("Programming",
            "Learn programming languages, algorithms, and software development");
        Track mathTrack = new Track("Mathematics",
            "Master mathematical concepts from algebra to calculus");
        Track scienceTrack = new Track("Science",
            "Explore physics, chemistry, and biology");
        Track historyTrack = new Track("History",
            "Discover world history and civilizations");

        trackRepository.save(programmingTrack);
        trackRepository.save(mathTrack);
        trackRepository.save(scienceTrack);
        trackRepository.save(historyTrack);

        // Create competitions
        // Competition 1: Active now (for testing)
        Competition comp1 = new Competition(
            programmingTrack,
            "Java Basics Quiz",
            "Test your knowledge of Java fundamentals",
            LocalDateTime.now().minusHours(1),  // Started 1 hour ago
            LocalDateTime.now().plusHours(23)   // Ends in 23 hours
        );
        competitionRepository.save(comp1);

        // Create questions for Competition 1
        Question q1 = new Question(comp1, "What is the correct way to declare an integer variable in Java?", 10);
        questionRepository.save(q1);
        
        Option q1o1 = new Option(q1, "int number = 10;", true);
        Option q1o2 = new Option(q1, "integer number = 10;", false);
        Option q1o3 = new Option(q1, "num number = 10;", false);
        Option q1o4 = new Option(q1, "var int number = 10;", false);
        optionRepository.save(q1o1);
        optionRepository.save(q1o2);
        optionRepository.save(q1o3);
        optionRepository.save(q1o4);

        Question q2 = new Question(comp1, "Which keyword is used to inherit a class in Java?", 10);
        questionRepository.save(q2);
        
        Option q2o1 = new Option(q2, "implements", false);
        Option q2o2 = new Option(q2, "extends", true);
        Option q2o3 = new Option(q2, "inherits", false);
        Option q2o4 = new Option(q2, "super", false);
        optionRepository.save(q2o1);
        optionRepository.save(q2o2);
        optionRepository.save(q2o3);
        optionRepository.save(q2o4);

        Question q3 = new Question(comp1, "What is the output of: System.out.println(5 + 3 + \"Java\");", 15);
        questionRepository.save(q3);
        
        Option q3o1 = new Option(q3, "53Java", false);
        Option q3o2 = new Option(q3, "8Java", true);
        Option q3o3 = new Option(q3, "5 + 3 + Java", false);
        Option q3o4 = new Option(q3, "Java8", false);
        optionRepository.save(q3o1);
        optionRepository.save(q3o2);
        optionRepository.save(q3o3);
        optionRepository.save(q3o4);

        // Competition 2: Upcoming
        Competition comp2 = new Competition(
            mathTrack,
            "Algebra Challenge",
            "Test your algebra skills",
            LocalDateTime.now().plusDays(1),    // Starts tomorrow
            LocalDateTime.now().plusDays(2)     // Ends in 2 days
        );
        competitionRepository.save(comp2);

        Question q4 = new Question(comp2, "What is the value of x in: 2x + 5 = 15?", 10);
        questionRepository.save(q4);
        
        Option q4o1 = new Option(q4, "x = 5", true);
        Option q4o2 = new Option(q4, "x = 10", false);
        Option q4o3 = new Option(q4, "x = 7.5", false);
        Option q4o4 = new Option(q4, "x = 3", false);
        optionRepository.save(q4o1);
        optionRepository.save(q4o2);
        optionRepository.save(q4o3);
        optionRepository.save(q4o4);

        // Competition 3: Upcoming
        Competition comp3 = new Competition(
            programmingTrack,
            "Python Fundamentals",
            "Test your Python programming knowledge",
            LocalDateTime.now().plusDays(3),
            LocalDateTime.now().plusDays(4)
        );
        competitionRepository.save(comp3);

        // Create sample posts
        Post post1 = new Post(user1, "Just completed my first Java quiz! Great experience learning about OOP concepts.");
        post1.addTrack(programmingTrack);
        post1.setLikesCount(5);
        postRepository.save(post1);

        Post post2 = new Post(user2, "Mathematics is beautiful! Just solved a complex calculus problem.");
        post2.addTrack(mathTrack);
        post2.setLikesCount(12);
        post2.setDislikesCount(1);
        postRepository.save(post2);

        Post post3 = new Post(user1, comp1, "Excited for the Java Basics Quiz! Who else is participating?");
        post3.addTrack(programmingTrack);
        post3.setLikesCount(8);
        postRepository.save(post3);

        Post post4 = new Post(user3, "Learning Spring Boot has been amazing. The framework is so powerful!");
        post4.addTrack(programmingTrack);
        post4.setLikesCount(15);
        postRepository.save(post4);

        System.out.println("Sample data initialized successfully!");
        System.out.println("Created " + userRepository.count() + " users");
        System.out.println("Created " + trackRepository.count() + " tracks");
        System.out.println("Created " + competitionRepository.count() + " competitions");
        System.out.println("Created " + questionRepository.count() + " questions");
        System.out.println("Created " + postRepository.count() + " posts");
    }
}
