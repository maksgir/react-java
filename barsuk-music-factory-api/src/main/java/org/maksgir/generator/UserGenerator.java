package org.maksgir.generator;

import org.maksgir.dao.domain.User;

import java.util.List;

public interface UserGenerator {
    User generate();
    List<User> generate(int count);
}
