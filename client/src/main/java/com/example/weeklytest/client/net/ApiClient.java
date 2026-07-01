package com.example.weeklytest.client.net;

import com.example.weeklytest.client.dto.*;
import com.example.weeklytest.client.session.AppSession;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

/**
 * Simple REST client used by the JavaFX UI.
 * All requests are blocking (wrapped in JavaFX background tasks by the UI code).
 */
public class ApiClient {
  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;
  private final String baseUrl;

  public ApiClient() {
    this.httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    this.objectMapper = new ObjectMapper();
    // Needed for java.time.Instant in server responses.
    this.objectMapper.registerModule(new JavaTimeModule());
    this.baseUrl = loadBaseUrl();
  }

  private String loadBaseUrl() {
    Properties props = new Properties();
    try (InputStream in = ApiClient.class.getClassLoader().getResourceAsStream("client.properties")) {
      if (in == null) {
        throw new IllegalStateException("Missing client.properties on classpath");
      }
      props.load(in);
      return props.getProperty("server.baseUrl", "http://localhost:8080");
    } catch (IOException e) {
      throw new RuntimeException("Failed to read client.properties", e);
    }
  }

  private URI uri(String path) {
    return URI.create(baseUrl + path);
  }

  private HttpRequest.Builder requestBuilder(String path, AppSession session) {
    HttpRequest.Builder b = HttpRequest.newBuilder()
        .uri(uri(path))
        .header("Content-Type", "application/json");
    if (session != null) {
      b.header("Authorization", "Bearer " + session.getToken());
    }
    return b;
  }

  private <T> T parseBody(HttpResponse<String> resp, Class<T> type) throws IOException {
    if (type == String.class) {
      //noinspection unchecked
      return (T) resp.body();
    }
    return objectMapper.readValue(resp.body(), type);
  }

  private <T> T parseBody(HttpResponse<String> resp, TypeReference<T> type) throws IOException {
    return objectMapper.readValue(resp.body(), type);
  }

  private ApiError parseError(HttpResponse<String> resp) {
    try {
      return objectMapper.readValue(resp.body(), ApiError.class);
    } catch (Exception e) {
      return new ApiError("Request failed with HTTP " + resp.statusCode());
    }
  }

  private void ensureSuccess(HttpResponse<String> resp) {
    if (resp.statusCode() >= 200 && resp.statusCode() < 300) return;
    ApiError err = parseError(resp);
    throw new ApiException(err.message(), resp.statusCode());
  }

  // ---------------- Auth ----------------
  public LoginResponse login(LoginRequest req) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/auth/login", null)
        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(req), StandardCharsets.UTF_8))
        .build();

    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, LoginResponse.class);
  }

  public void register(RegisterRequest req) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/auth/register", null)
        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(req), StandardCharsets.UTF_8))
        .build();

    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
  }

  // ---------------- Faculty ----------------
  public List<SubjectDto> getFacultySubjects(AppSession session) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/subjects", session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, new TypeReference<List<SubjectDto>>() {});
  }

  public SubjectDto createSubject(AppSession session, SubjectCreateRequest req) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/subjects", session)
        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(req), StandardCharsets.UTF_8))
        .build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, SubjectDto.class);
  }

  public QuestionDto addQuestion(AppSession session, long subjectId, QuestionCreateRequest req) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/subjects/" + subjectId + "/questions", session)
        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(req), StandardCharsets.UTF_8))
        .build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, QuestionDto.class);
  }

  public List<QuestionDto> listQuestions(AppSession session, long subjectId) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/subjects/" + subjectId + "/questions", session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, new TypeReference<List<QuestionDto>>() {});
  }

  public WeeklyTestDto generateWeeklyTest(AppSession session, long subjectId, GenerateWeeklyTestRequest req) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/subjects/" + subjectId + "/weekly-tests", session)
        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(req), StandardCharsets.UTF_8))
        .build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, WeeklyTestDto.class);
  }

  public List<WeeklyTestDto> listMyWeeklyTests(AppSession session) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/weekly-tests", session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, new TypeReference<List<WeeklyTestDto>>() {});
  }

  public FacultyResultsPage getWeeklyTestResults(AppSession session, long weeklyTestId) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/faculty/weekly-tests/" + weeklyTestId + "/results", session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, FacultyResultsPage.class);
  }

  // ---------------- Student ----------------
  public List<WeeklyTestDto> listAvailableTests(AppSession session, int weekNumber) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/student/tests?weekNumber=" + weekNumber, session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, new TypeReference<List<WeeklyTestDto>>() {});
  }

  public TestQuestionsResponse getTestQuestions(AppSession session, long weeklyTestId) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/student/tests/" + weeklyTestId + "/questions", session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, TestQuestionsResponse.class);
  }

  public SubmitTestResponse submitTest(AppSession session, long weeklyTestId, SubmitTestRequest req) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/student/tests/" + weeklyTestId + "/submissions", session)
        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(req), StandardCharsets.UTF_8))
        .build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, SubmitTestResponse.class);
  }

  public List<ResultDto> myResults(AppSession session) throws IOException, InterruptedException {
    HttpRequest httpRequest = requestBuilder("/api/student/me/results", session).GET().build();
    HttpResponse<String> resp = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
    ensureSuccess(resp);
    return parseBody(resp, new TypeReference<List<ResultDto>>() {});
  }
}

