package com.unicauca.UsersManagement.validation;
import com.unicauca.UsersManagement.entity.Person;
import com.unicauca.UsersManagement.service.PersonService;
import jakarta.transaction.Transactional;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoginValidation {

    @Autowired
    PersonService personService;

    @Transactional
    public boolean validateLogin(String email, String password) {

        Person person = personService.findByUser_Email(email);
        if (person == null) {
            return false;
        }
        String userPass = person.getUser().getPassword();

        return BCrypt.checkpw(password, userPass);
    }

    public String encryptPassword(String password) {
         return BCrypt.hashpw(password, BCrypt.gensalt());
    }

}
