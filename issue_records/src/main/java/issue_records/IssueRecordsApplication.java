package issue_records;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class IssueRecordsApplication {

	public static void main(String[] args) {
		SpringApplication.run(IssueRecordsApplication.class, args);
	}

}
