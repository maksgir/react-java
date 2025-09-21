package org.maksgir.factory;

import org.maksgir.dao.domain.User;
import org.maksgir.factory.dto.UserRequest;

public interface UserFactory {
    User create(UserRequest request);
}
