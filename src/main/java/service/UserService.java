package service;

import dao.UserDao;
import dao.iplm.UserDaoiplm;
import model.User;
import util.PasswordUtil;

import java.util.List;

public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDaoiplm();
    }

    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    public boolean addUser(User user) {
        if (user == null || user.getUsername() == null || user.getPasswordHash() == null ||
                user.getFullName() == null || user.getEmail() == null || user.getPhone() == null) {
            return false;
        }

        String hashed = PasswordUtil.hashPassword(user.getPasswordHash());
        user.setPasswordHash(hashed);

        return userDao.addUser(user);
    }

    public boolean updateUser(User currentUser) {
        if (currentUser == null || currentUser.getId() <= 0) {
            System.out.println("Không tìm thấy thông tin người dùng!");
            return false;
        }

        User updatedUser = new User();
        updatedUser.setId(currentUser.getId());
        updatedUser.setUsername(currentUser.getUsername());
        updatedUser.setFullName(currentUser.getFullName());
        updatedUser.setEmail(currentUser.getEmail());
        updatedUser.setPhone(currentUser.getPhone());
        updatedUser.setDepartment(currentUser.getDepartment());
        updatedUser.setRole(currentUser.getRole());

        return userDao.updateUser(updatedUser);
    }

    public boolean deleteUser(int id) {
        if (id <= 0) {
            return false;
        }

        User user = userDao.getUserById(id);
        if (user == null) {
            return false;
        }

        if ("admin".equalsIgnoreCase(user.getRole())) {
            System.err.println("Không được phép xóa tài khoản Admin!");
            return false;
        }

        return userDao.deleteUser(id);
    }

    public boolean findUserByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return false;
        }
        return userDao.findUserByName(keyword.trim());
    }

    public User getUserById(int id) {
        if (id <= 0) {
            return null;
        }
        return userDao.getUserById(id);
    }

    public User login(String username, String password) {
        try {
            if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
                System.out.println("Tên đăng nhập và mật khẩu không được để trống!");
                return null;
            }

            User user = userDao.login(username.trim(), password);

            if (user != null) {
                System.out.println("Đăng nhập thành công! Chào " + user.getFullName());

                NotificationService.showNotifications(user.getId());

                return user;
            } else {
                System.out.println("Tên đăng nhập hoặc mật khẩu không đúng!");
                return null;
            }
        } catch (Exception e) {
            System.out.println("Lỗi đăng nhập: " + e.getMessage());
            return null;
        }
    }

    public List<User> getSupportStaff() {
        return userDao.getSupportStaff();
    }
}