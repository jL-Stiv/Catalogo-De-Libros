package com.aluracursos.DesafioCatalogoDeLibros;




import com.aluracursos.DesafioCatalogoDeLibros.principal.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
/*public class DesafioApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplicationRunListener
	}*/

public class DesafioApplication implements CommandLineRunner{

	@Autowired
	private final Principal principal;

    public DesafioApplication(Principal principal) {
        this.principal = principal;
    }

    public static void main(String[] args) {
		SpringApplication.run(DesafioApplication.class, args);

	}


	@Override
	public void run(String... args) throws Exception {
		principal.mostrarMenu();

	}
}






