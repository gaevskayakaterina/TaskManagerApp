package com.example.taskmanager.controllers;

import com.example.taskmanager.models.Role;
import com.example.taskmanager.models.Status;
import com.example.taskmanager.models.Task;
import com.example.taskmanager.models.User;
import com.example.taskmanager.repository.*;

import com.example.taskmanager.service.MessageService;
import com.example.taskmanager.service.StatusService;
import com.example.taskmanager.service.TaskService;
import com.example.taskmanager.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class TaskController {
    @Autowired
    private TaskService taskService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ImportanceRepository importanceRepository;

    @Autowired
    private StatusRepository statusRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private StatusService statusService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @RequestMapping("/greeting")
    public String Greet(Model model){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        // Получаем первую роль (обычно у пользователя одна основная роль)
        String role = ""; // дефолтное значение
        if (!authentication.getAuthorities().isEmpty()) {
            role = authentication.getAuthorities().iterator().next().getAuthority();
        }

        model.addAttribute("username", username);
        model.addAttribute("role", role); // ← передаём роль в шаблон

        return "greeting";
    };



    @RequestMapping("/calendar")
    public String calendar(Model model){
        // Получаем текущего пользователя
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login";
        }
        String username = authentication.getName();

        User currentUser = userRepository.findByUsername(username);



        // Преобразуем LocalDate в LocalDateTime
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.plusMonths(1).withDayOfMonth(now.plusMonths(1).lengthOfMonth());

        // Преобразование в LocalDateTime
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        List<Task> tasks = null;
        if (currentUser.getRole() == Role.ROLE_USER) {
            tasks = taskService.findTaskByDeadlineAndExecutor(startDateTime, endDateTime, currentUser);
        } else {
            tasks = taskService.findTasksByDeadlineBetween(startDateTime, endDateTime);
        }
//        List<Task> tasks = taskService.findTasksByDeadlineBetween(startDateTime, endDateTime);


        // Преобразуем задачи в JSON
        List<Map<String, Object>> taskList = new ArrayList<>();
        for (Task task : tasks) {
            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("name", task.getName());

            // Преобразуем LocalDateTime в строку
            String deadlineStr = task.getDeadline().toLocalDate().toString();
            taskMap.put("deadline", deadlineStr);

            taskList.add(taskMap);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        String tasksJson = objectMapper.writeValueAsString(taskList);
        model.addAttribute("tasksJson", tasksJson);

        return "calendar";
    }

    @RequestMapping("/")
    public String showTasks(Model model) {
        List<Task> tasks = taskService.findAllTasks();
        model.addAttribute("tasks", tasks);



        // Получаем текущего пользователя
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login"; // или показать страницу без задач
        }

        String username = authentication.getName();


        User currentUser = userRepository.findByUsername(username);
        Map<String, Long> statusCounts = taskService.countTasksByStatusName(currentUser);

        // Для каждой задачи считаем количество непрочитанных сообщений
        Map<Integer, Integer> unreadCounts = new HashMap<>();
        for (Task task : tasks) {
            Integer count = messageService.countUnreadMessagesByTaskAndUser(task.getId(), currentUser.getId());
            unreadCounts.put(task.getId(), count);
        }

        Map<String, Long> statusCountsExcecutor = taskService.countTasksByStatusNameAnsExcecutor(currentUser);

        // Получаем задачи со статусом "Черновик" (для текущего пользователя)
        Status draftStatus = statusRepository.findByName("Черновик");
        List<Task> tasksDraft = taskService.findTasksByAuthorAndStatus(currentUser, draftStatus);

        // Получаем задачи со статусом "Назначена" (для текущего пользователя)
        Status sendStatus = statusRepository.findByName("Назначена");
        List<Task> tasksSend = taskService.findTasksByAuthorAndStatus(currentUser, sendStatus);

        // Получаем задачи со статусом "В работе" (для текущего пользователя)
        Status WorkStatus = statusRepository.findByName("В работе");
        List<Task> tasksInWork = taskService.findTasksByAuthorAndStatus(currentUser, WorkStatus);

        // Получаем задачи со статусом "На проверке" (для текущего пользователя)
        Status ReviewStatus = statusRepository.findByName("На проверке");
        List<Task> tasks_review = taskService.findTasksByAuthorAndStatus(currentUser, ReviewStatus);

        // Получаем задачи со статусом "Выполненно" (для текущего пользователя)
        Status DoneStatus = statusRepository.findByName("Закрыта");
        List<Task> tasks_done = taskService.findTasksByAuthorAndStatus(currentUser, DoneStatus);

        // Получаем задачи со статусом "Отменено" (для текущего пользователя)
        Status CancelStatus = statusRepository.findByName("Отменена");
        List<Task> tasks_cancel = taskService.findTasksByAuthorAndStatus(currentUser, CancelStatus);

        // Получаем задачи, назначенные текущему пользователю (ЗАДАЧИ МНЕ)
        List<Task> tasksAssignedToMe = taskService.findTasksByExecutor(currentUser);

        // Получаем задачи, назначенные текущему пользователю  в статусе назанчены
        List<Task> tasksSendToMe = taskService.findTasksByExecutorAndStatus(currentUser, sendStatus);
        // Получаем задачи, назначенные текущему пользователю в статусе работе
        List<Task> tasksInMyWork = taskService.findTasksByExecutorAndStatus(currentUser, WorkStatus);
        // Получаем задачи, назначенные текущему пользователю в статусе на проверке
        List<Task> MytasksInChecking = taskService.findTasksByExecutorAndStatus(currentUser, ReviewStatus);
        // Получаем задачи, назначенные текущему пользователю в статусе сделано
        List<Task> MytasksDone = taskService.findTasksByExecutorAndStatus(currentUser, DoneStatus);

        // Получаем задачи, созданные текущим пользователем (ЗАДАЧИ ОТ МЕНЯ)
        List<Task> tasksCreatedByMe = taskService.findTasksByAuthor(currentUser);
        int tasksAssignedToMe_count = tasksAssignedToMe.size();
        int tasksCreatedByMe_count = tasksCreatedByMe.size();

        model.addAttribute("ToMe_count", tasksAssignedToMe_count);
        model.addAttribute("ByMe_count", tasksCreatedByMe_count);


        List<Status> limitedStatuses = statusRepository.findAll().stream()
                .limit(2)
                .collect(Collectors.toList());

        model.addAttribute("tasks_draft", tasksDraft); // Добавляем в модель черновики
        model.addAttribute("tasks_send", tasksSend);
        model.addAttribute("tasks_in_progress", tasksInWork);
        model.addAttribute("tasks_send_to_me", tasksSendToMe);
        model.addAttribute("tasks_in_my_work", tasksInMyWork);
        model.addAttribute("tasks_review", tasks_review);   //задачи на проверке для автора
        model.addAttribute("my_tasks_in_checking", MytasksInChecking);
        model.addAttribute("tasks_completed", tasks_done);
        model.addAttribute("my_tasks_are_completed", MytasksDone);
        model.addAttribute("tasks_cancel", tasks_cancel);


        model.addAttribute("importances", importanceRepository.findAll());
        model.addAttribute("statuses", statusRepository.findAll());
        model.addAttribute("statuses_for_creating", limitedStatuses);

        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("statusCounts", statusCounts);
        model.addAttribute("statusCountsExcecutor", statusCountsExcecutor);
        model.addAttribute("unreadCounts", unreadCounts);


        return "index";
    }



    @PostMapping("/create_task")
    public String createTask( Authentication authentication,
            @RequestParam String title,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime deadline,
            @RequestParam Integer importanceId, @RequestParam String authorId,
            @RequestParam Integer executorId,
            @RequestParam Integer statusId,
            @RequestParam(value = "attachments", required = false) MultipartFile[] files
    ) {

        User currentUser = userRepository.findByUsername(authentication.getName());


        Task createdTask = taskService.createTask(title, content, deadline, importanceId, authentication.getName(), executorId, statusId);

        return "redirect:/";
    }





    @GetMapping("/editTask/{id}")
    public String editTask(Model model, @PathVariable Integer id) {
        Task task = taskService.findById(id);
        List<Status> allowedStatuses = statusService.findAllowedStatus(id);
        model.addAttribute("task", task);
        model.addAttribute("importances", importanceRepository.findAll());
        model.addAttribute("statuses", allowedStatuses);
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("formattedDeadline",
                task.getDeadline() != null ?
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm").format(task.getDeadline()) :
                        "");
        return "editTask";
    }




    @PostMapping("/save")
    public String saveTask(
            @RequestParam Integer id,
            @RequestParam String name,
            @RequestParam String content,
            @RequestParam Integer importanceId,
            @RequestParam Integer statusId,
            @RequestParam Integer authorId,
            @RequestParam Integer executorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime deadline) {

        taskService.updateTask(id, name, content, importanceId, statusId, authorId, executorId, deadline);
        return "redirect:/";
    }

    @Transactional
    @RequestMapping("/delete/{id}")
    public String deleteChild(@PathVariable Integer id){
        // Сначала удаляем все сообщения задачи
        messageRepository.deleteByTaskId(id);
        taskService.deleteById(id);
        return "redirect:/";

    }


    @GetMapping("/team")
    public String showTeam(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().stream()
                .map(grantedAuthority -> grantedAuthority.getAuthority())
                .findFirst()
                .orElse("ROLE_USER");


        if (!"ROLE_LEADER".equals(role)) {
            return "redirect:/"; // Перенаправляем на главную
        }

        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);

        return "team";
    }


    @RequestMapping("/spesial_task")
    public String showspecialTask(Model model) {
        // Получаем текущего пользователя
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login"; // или показать страницу без задач
        }

        String username = authentication.getName();

        User currentUser = userRepository.findByUsername(username);
        // Получаем задачи, назначенные текущему пользователю (ЗАДАЧИ МНЕ)
        List<Task> tasksAssignedToMe = taskService.findTasksByExecutor(currentUser);

        // Получаем задачи, созданные текущим пользователем (ЗАДАЧИ ОТ МЕНЯ)
        List<Task> tasksCreatedByMe = taskService.findTasksByAuthor(currentUser);
        model.addAttribute("username", username);
        model.addAttribute("tasksAssignedToMe", tasksAssignedToMe);   // ← Задачи мне
        model.addAttribute("tasksCreatedByMe", tasksCreatedByMe);     // ← Задачи от меня
        return "tasks_for";

    }


    @PostMapping("/tasks/{id}/sendToExecution")
    public String sendTaskToExecution(@PathVariable Integer id) {
        // 1. Найти задачу
        Task task = taskService.findById(id);

        // Ищем статус по имени
        Status status = statusRepository.findByName("Назначена");

        // 2. Обновить статус
        task.setStatus(status); // или другой статус

        // 3. Сохранить изменения
        taskService.save(task);

        // 4. Перенаправить обратно на страницу с задачами
        return "redirect:/"; // или ваш путь
    }

    @PostMapping("/tasks/{id}/takeToWork")
    public String takeToWork(@PathVariable Integer id) {
        // 1. Найти задачу
        Task task = taskService.findById(id);

        // Ищем статус по имени
        Status status = statusRepository.findByName("В работе");

        // 2. Обновить статус
        task.setStatus(status); // или другой статус

        // 3. Сохранить изменения
        taskService.save(task);
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/SendToChek")
    public String SendToChek(@PathVariable Integer id) {
        // 1. Найти задачу
        Task task = taskService.findById(id);
        // Ищем статус по имени
        Status status = statusRepository.findByName("На проверке");
        // 2. Обновить статус
        task.setStatus(status);
        // 3. Сохранить изменения
        taskService.save(task);
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/TaskIsDone")
    public String TaskIsDone(@PathVariable Integer id) {
        // 1. Найти задачу
        Task task = taskService.findById(id);
        // Ищем статус по имени
        Status status = statusRepository.findByName("Закрыта");
        // 2. Обновить статус
        task.setStatus(status);
        // 3. Сохранить изменения
        taskService.save(task);
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/TaskIsNotDone")
    public String TaskIsNotDone(@PathVariable Integer id) {
        // 1. Найти задачу
        Task task = taskService.findById(id);
        // Ищем статус по имени
        Status status = statusRepository.findByName("В работе");
        // 2. Обновить статус
        task.setStatus(status);
        // 3. Сохранить изменения
        taskService.save(task);
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/Cancel_task")
    public String Cancel_task(@PathVariable Integer id) {
        // 1. Найти задачу
        Task task = taskService.findById(id);
        // Ищем статус по имени
        Status status = statusRepository.findByName("Отменена");
        // 2. Обновить статус
        task.setStatus(status);
        // 3. Сохранить изменения
        taskService.save(task);
        return "redirect:/";
    }

    @GetMapping("/result/{id}")
    public String showResultForm(@PathVariable Integer id, Model model) {
        Task task = taskService.findById(id);
        if (task == null) {
            return "redirect:/"; // или на любую другую страницу
        }
        model.addAttribute("task", task);
        return "result_of_task"; // ваш шаблон
    }

    @PostMapping("/result/{id}")
    public String saveResult(@PathVariable Integer id,
                             @RequestParam String resultText) {
        Task task = taskService.findById(id);
        if (task != null) {
            task.setResult(resultText);
            taskService.save(task);
        }
        return "redirect:/"; // или на главную страницу
    }

    @PostMapping("/get_to_draft/{id}")
    public String returnToDraft(@PathVariable Integer id) {
        Task task = taskService.findById(id);
        Status status = statusRepository.findByName("Черновик");
        task.setStatus(status);
        taskService.save(task);
        return "redirect:/";
    }

}
