package be.esi.lexandria.model.login;

import be.esi.lexandria.model.dto.UserDTO;
import be.esi.lexandria.model.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserManagerTest {

    private UserManager userManager;
    private UserRepository mockRepo;
    private  UserDTO mockUser ;
    private String USERNAME;
    private String PASSWORD;
    private String SALT;
    private String HASHEDPASSWORD;


    @BeforeEach
    void setUp() {
        mockRepo = mock(UserRepository.class);
        userManager = new UserManager(mockRepo);
        this.USERNAME = "Oussama";
        this.PASSWORD = "password123";

        this.SALT= PasswordUtils.generateSalt();
        this.HASHEDPASSWORD = PasswordUtils.hash(PASSWORD, SALT);
        mockUser = new UserDTO(USERNAME, HASHEDPASSWORD, SALT);
        when(mockRepo.findAll()).thenReturn(List.of(mockUser));

    }

    @AfterEach
    void logOut(){
        userManager.logout();
    }


    @Test
    void testAuthenticateSuccess(){
        System.out.println("testAuthenticateSuccess");
        boolean registrationResult = userManager.authenticate(USERNAME, PASSWORD);
        assertTrue(registrationResult);
        assertTrue(UserManager.isAuthenticated());
    }
    @Test
    void testAuthenticateFailed(){
        System.out.println("testAuthenticateFailed");
        boolean registrationResult  = userManager.authenticate(USERNAME,"WRONGPASSWORD");
        assertFalse(registrationResult);

    }

    @Test
    void testRegisterSuccess(){
        System.out.println("testRegisterSuccess");
        when(mockRepo.save(any())).thenReturn(true);
        String newUser = "Jashan";
        String password = "MonMDP";
        boolean result = userManager.register(newUser,password);
        assertTrue(result);
    }
    @Test
    void testRegisterFailed(){
        System.out.println("testRegisterFail");
        //pseudo already in table
        String newUser = "Oussama";
        String password = "MonMDP";
        when(mockRepo.save(any())).thenReturn(false);
        boolean result = userManager.register(newUser,password);
        assertFalse(result);
    }

    @Test
    void testGetUsernameSuccess(){
        System.out.println("testGetUsernameSuccess");
        boolean result = userManager.authenticate(USERNAME, PASSWORD);
        assertTrue(result);
        assertEquals(USERNAME,UserManager.getUsername());
    }

    @Test
    void testGetUsernameFailed(){
        System.out.println("testGetUsernameFailed");
        assertNull(UserManager.getUsername());
    }

    @Test
    void testGetId(){
        System.out.println("testGetId");
        when(mockRepo.findIDByPseudo(USERNAME)).thenReturn(42);
        boolean result = userManager.authenticate(USERNAME, PASSWORD);
        assertTrue(result);
        assertEquals(42,UserManager.getUserId());
    }

}