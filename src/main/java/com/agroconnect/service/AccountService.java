package com.agroconnect.service;

import com.agroconnect.dao.AccountDAO;
import com.agroconnect.model.Account;

import java.sql.SQLException;
import java.util.List;

/**
 * Lógica de negocio para la gestión de cuentas de usuario.
 * Los servlets solo llaman métodos de esta clase; nunca al DAO directamente.
 */
public class AccountService {

    private final AccountDAO accountDAO;

    public AccountService(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    /**
     * Autentica un usuario campesino o distribuidor.
     * @return la cuenta si las credenciales son válidas, null si no.
     */
    public Account authenticate(String username, String password, String type)
            throws SQLException {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }
        return accountDAO.findByCredentials(username, password, type);
    }

    /** Devuelve todas las cuentas registradas. */
    public List<Account> getAllAccounts() throws SQLException {
        return accountDAO.findAll();
    }

    /** Busca cuenta por nombre de usuario. */
    public Account findByUsername(String username) throws SQLException {
        return accountDAO.findByUsername(username);
    }

    /**
     * Crea una nueva cuenta con validaciones de negocio.
     * @throws IllegalArgumentException si los datos no son válidos.
     * @throws SQLException             si ya existe el username o hay error de BD.
     */
    public void createAccount(String username, String password,
                               String type, String location, String phone)
            throws IllegalArgumentException, SQLException {

        // Validaciones de negocio
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        if (!"farmer".equals(type) && !"distributor".equals(type))
            throw new IllegalArgumentException("Tipo de cuenta inválido.");
        if ("farmer".equals(type)) {
            if (location == null || location.isBlank())
                throw new IllegalArgumentException("La ubicación es obligatoria para campesinos.");
            if (phone == null || phone.isBlank())
                throw new IllegalArgumentException("El teléfono es obligatorio para campesinos.");
        }
        if (accountDAO.findByUsername(username) != null)
            throw new IllegalArgumentException("El usuario «" + username + "» ya existe.");

        Account account = new Account();
        account.setUsername(username.trim());
        account.setPassword(password);      // TODO producción: BCrypt.hashpw(password, BCrypt.gensalt())
        account.setType(type);
        account.setActive(true);
        account.setLocation("farmer".equals(type) ? location.trim() : null);
        account.setPhone("farmer".equals(type) ? phone.trim() : null);

        accountDAO.create(account);
    }

    /** Activa o desactiva una cuenta. */
    public void toggleActive(int accountId) throws SQLException {
        if (accountId <= 0)
            throw new IllegalArgumentException("ID de cuenta inválido.");
        accountDAO.toggleActive(accountId);
    }

    /** Elimina una cuenta permanentemente. */
    public void deleteAccount(int accountId) throws SQLException {
        if (accountId <= 0)
            throw new IllegalArgumentException("ID de cuenta inválido.");
        accountDAO.delete(accountId);
    }
}
