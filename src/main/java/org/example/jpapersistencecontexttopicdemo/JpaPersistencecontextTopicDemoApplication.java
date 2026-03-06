package org.example.jpapersistencecontexttopicdemo;

import jakarta.persistence.EntityManager;

import jakarta.persistence.EntityTransaction;
import org.example.jpapersistencecontexttopicdemo.model.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

@SpringBootApplication
public class JpaPersistencecontextTopicDemoApplication implements CommandLineRunner {
	
	private static final Logger log = LoggerFactory.getLogger(JpaPersistencecontextTopicDemoApplication.class);
	private final LocalContainerEntityManagerFactoryBean entityManagerFactoryBean;

    public JpaPersistencecontextTopicDemoApplication(LocalContainerEntityManagerFactoryBean entityManagerFactoryBean) {
        this.entityManagerFactoryBean = entityManagerFactoryBean;
    }

    public static void main(String[] args) {
		SpringApplication.run(JpaPersistencecontextTopicDemoApplication.class, args);
	}
	
	@Override
	public void run(String... args) {
//		nonTransactionalPersistence();

		transactionalPersistence();
	}

	private void nonTransactionalPersistence() {
		// Step 0: Create post
		Post post = new Post("First post title", "Some description for post.");
		EntityManager entityManager = entityManagerFactoryBean.getObject().createEntityManager();

		// Step 1: Persist
		entityManager.persist(post);
		log.info("Step 1: The post entity identifier is {}", post.getId());

		// Step 2: Select
		Post selectedPost = entityManager.find(Post.class, post.getId());
		log.info("Step 2: selectedPost: {}", selectedPost.toString());
		log.info("Step 2: selectedPost is equal to post: {}", selectedPost == post);

		// Step 3: Update
		post.setDescription("Step 3: Updated description for first post");

		// Step 4: Select
		Post selectedPost2 = entityManager.find(Post.class, post.getId());
		log.info("Step 4: selectedPost: {}", selectedPost2.toString());
		log.info("Step 4: selectedPost is equal to post: {}", selectedPost2 == post);

		// Step 5: Select
		EntityManager entityManager2 = entityManagerFactoryBean.getObject().createEntityManager();
		Post post2 = entityManager2.find(Post.class, post.getId());
		log.info("Step 5: post2: {}", post2.toString());
		log.info("Step 5: post2 is equal to post: {}", post2 == post);
	}

	private void transactionalPersistence() {
		// Step 0: Create post
		Post post = new Post("First post title", "Some description for post.");
		EntityManager entityManager = entityManagerFactoryBean.getObject().createEntityManager();

		// Create and begin transaction
		EntityTransaction transaction = entityManager.getTransaction();
		transaction.begin();

		// Step 1: Persist
		entityManager.persist(post);
		log.info("Step 1: The post entity identifier is {}", post.getId());

		// Step 2: Select
		Post selectedPost = entityManager.find(Post.class, post.getId());
		log.info("Step 2: selectedPost: {}", selectedPost.toString());
		log.info("Step 2: selectedPost is equal to post: {}", selectedPost == post);

		// Step 3: Update
		post.setDescription("Step 3: Updated description for first post");

		// Step 4: Select
		Post selectedPost2 = entityManager.find(Post.class, post.getId());
		log.info("Step 4: selectedPost: {}", selectedPost2.toString());
		log.info("Step 4: selectedPost is equal to post: {}", selectedPost2 == post);

		// Commit all changes to database
		transaction.commit();

		// Step 5: Select
		EntityManager entityManager2 = entityManagerFactoryBean.getObject().createEntityManager();
		Post post2 = entityManager2.find(Post.class, post.getId());
		log.info("Step 5: post2: {}", post2.toString());
		log.info("Step 5: post2 is equal to post: {}", post2 == post);


		// Clear context
		log.info("{}",System.identityHashCode(post));
		entityManager.clear();

		Post post3 = entityManager.find(Post.class, post.getId());
		log.info("Step 6: post3: {}", post3.toString());
		log.info("Step 6: post3 is equal to post: {}", post3 == post);

		log.info("{}\n{}",System.identityHashCode(post), System.identityHashCode(post3));
	}
}
