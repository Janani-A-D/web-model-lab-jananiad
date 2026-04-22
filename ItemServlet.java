package controller;

import dao.ItemDAO;
import model.Item;
import model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

public class ItemServlet extends HttpServlet {
    private final ItemDAO itemDAO = new ItemDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if ("edit".equals(action)) {
            int itemId = parseId(request.getParameter("id"));
            Item item = itemDAO.getItemByIdAndUserId(itemId, user.getId());
            request.setAttribute("editItem", item);
        } else if ("delete".equals(action)) {
            int itemId = parseId(request.getParameter("id"));
            if (itemDAO.deleteItem(itemId, user.getId())) {
                request.setAttribute("success", "Item deleted successfully.");
            } else {
                request.setAttribute("error", "Could not delete item.");
            }
        }

        List<Item> items = itemDAO.getItemsByUserId(user.getId());
        request.setAttribute("items", items);
        request.getRequestDispatcher("crud.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        String title = request.getParameter("title");
        String description = request.getParameter("description");

        if (isBlank(title) || isBlank(description)) {
            request.setAttribute("error", "Title and description are required.");
            loadItemsAndForward(request, response, user.getId());
            return;
        }

        Item item = new Item();
        item.setTitle(title.trim());
        item.setDescription(description.trim());
        item.setUserId(user.getId());

        if ("update".equals(action)) {
            item.setId(parseId(request.getParameter("id")));

            if (itemDAO.updateItem(item)) {
                request.setAttribute("success", "Item updated successfully.");
            } else {
                request.setAttribute("error", "Could not update item.");
            }
        } else {
            if (itemDAO.addItem(item)) {
                request.setAttribute("success", "Item added successfully.");
            } else {
                request.setAttribute("error", "Could not add item.");
            }
        }

        loadItemsAndForward(request, response, user.getId());
    }

    private void loadItemsAndForward(HttpServletRequest request, HttpServletResponse response, int userId)
            throws ServletException, IOException {
        List<Item> items = itemDAO.getItemsByUserId(userId);
        request.setAttribute("items", items);
        request.getRequestDispatcher("crud.jsp").forward(request, response);
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        return (User) session.getAttribute("user");
    }

    private int parseId(String idValue) {
        try {
            return Integer.parseInt(idValue);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
