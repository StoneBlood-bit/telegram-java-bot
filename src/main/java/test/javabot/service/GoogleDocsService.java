package test.javabot.service;

import test.javabot.model.Feedback;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.docs.v1.Docs;
import com.google.api.services.docs.v1.DocsScopes;
import com.google.api.services.docs.v1.model.BatchUpdateDocumentRequest;
import com.google.api.services.docs.v1.model.Document;
import com.google.api.services.docs.v1.model.InsertTextRequest;
import com.google.api.services.docs.v1.model.Location;
import com.google.api.services.docs.v1.model.Request;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GoogleDocsService {
    private static final String APPLICATION_NAME = "Feedback Analyzer";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String TOKENS_DIRECTORY_PATH = "/tokens";

    private Docs docsService;
    private Drive driveService;

    public GoogleDocsService() throws Exception {
        this.docsService = getDocsService();
        this.driveService = getDriveService();
    }

    private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
        InputStream in = new FileInputStream("C:\\Users\\brkal\\Desktop\\JAVA\\TEST\\javabot\\src\\main\\resources\\credentials.json");
        GoogleClientSecrets clientSecrets =
                GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, List.of(
                DocsScopes.DOCUMENTS,
                DriveScopes.DRIVE_FILE
        ))
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline")
                .build();

        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
    }

    private static Docs getDocsService() throws Exception {
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        Credential credential = getCredentials(HTTP_TRANSPORT);
        return new Docs.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    private static Drive getDriveService() throws Exception {
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        Credential credential = getCredentials(HTTP_TRANSPORT);
        return new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    public void createFeedbackDoc(Feedback feedback) throws IOException {
        Document doc = new Document()
                .setTitle("Feedback - " + LocalDateTime.now());
        doc = docsService.documents().create(doc).execute();

        List<Request> requests = List.of(
                new Request().setInsertText(new InsertTextRequest()
                        .setText("""
                                Користувач: %s
                                Відгук: %s

                                Аналіз:
                                - Сентимент: %s
                                - Критичність: %d
                                - Рекомендація: %s
                                """.formatted(
                                        feedback.getUser().toString(),
                                        feedback.getMessage(),
                                        feedback.getSentiment(),
                                        feedback.getCriticalLevel(),
                                        feedback.getSolution()
                        ))
                        .setLocation(new Location().setIndex(1)))
        );

        docsService.documents().batchUpdate(doc.getDocumentId(), new BatchUpdateDocumentRequest().setRequests(requests)).execute();
    }

}
