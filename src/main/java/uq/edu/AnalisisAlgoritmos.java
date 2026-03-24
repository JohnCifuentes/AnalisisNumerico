package uq.edu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.Collections;

@SpringBootApplication
public class AnalisisAlgoritmos {

    public static void main(String[] args) {
        SpringApplication.run(AnalisisAlgoritmos.class, args);

        ArrayList<Object> collections = new ArrayList<>();
        collections.sort(Collections.reverseOrder());

    }

}
