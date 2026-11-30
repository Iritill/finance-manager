package com.finance.core.service;

import com.finance.core.model.Category;
import java.util.List;

public interface CategoryService {

    Category add(String login, String name);

    Category rename(String login, String oldName, String newName);

    Category remove(String login, String name);

    List<Category> list(String login);
}
