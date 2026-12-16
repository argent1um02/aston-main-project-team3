package com.team3.model;

import com.team3.validation.UserValidator;

import java.util.Objects;

public class User {

    private final int id;
    private final String name;
    private final String password;
    private final String email;

    private User(UserBuilder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.password = builder.password;
        this.email = builder.email;
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return id == user.id
                && Objects.equals(name, user.name)
                && Objects.equals(password, user.password)
                && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, password, email);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", password='" + password + '\'' +
                ", email='" + email + '\'' +
                '}';
    }

    public static class UserBuilder {
        private int id;
        private String name;
        private String password;
        private String email;

        public UserBuilder id(int id) {
            this.id = id;
            return this;
        }

        public UserBuilder name(String name) {
            this.name = name;
            return this;
        }

        public UserBuilder password(String password) {
            this.password = password;
            return this;
        }

        public UserBuilder email(String email) {
            this.email = email;
            return this;
        }

        public User build() {
            String normalizedName = (name != null) ? name.trim() : null;
            String normalizedEmail = (email != null) ? email.trim() : null;

            UserValidator.validateAll(id, normalizedName, password, normalizedEmail);

            this.name = normalizedName;
            this.email = normalizedEmail;
            return new User(this);
        }
    }
}