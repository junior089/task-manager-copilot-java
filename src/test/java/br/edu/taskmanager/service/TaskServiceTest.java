package br.edu.taskmanager.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import br.edu.taskmanager.dto.TaskRequest; import br.edu.taskmanager.entity.*; import br.edu.taskmanager.exception.TaskNotFoundException; import br.edu.taskmanager.repository.TaskRepository;
import java.util.List; import java.util.Optional; import org.junit.jupiter.api.*; import org.mockito.*;
class TaskServiceTest {
 @Mock TaskRepository repository; @InjectMocks TaskService service;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);}
 @Test void shouldCreateTaskWhenInputIsValid(){Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.MEDIUM);when(repository.save(any(Task.class))).thenReturn(task);var result=service.create(new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.MEDIUM));assertEquals("Estudar Copilot",result.title());verify(repository).save(any(Task.class));}
 @Test void shouldThrowWhenTaskDoesNotExist(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.findById(99L));}
 @Test void shouldDeleteExistingTask(){Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));service.delete(1L);verify(repository).delete(task);}
 @Test void shouldUpdateExistingTask(){Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));var result=service.update(1L,new TaskRequest("Título novo","Nova descrição",TaskStatus.DONE,TaskPriority.LOW));assertEquals(TaskStatus.DONE,result.status());assertEquals("Título novo",result.title());}
 @Test void shouldSavePriorityWhenCreatingTask(){
  // Arrange
  when(repository.save(any(Task.class))).thenAnswer(i->i.getArgument(0));
  // Act
  var result=service.create(new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH));
  // Assert
  ArgumentCaptor<Task> captor=ArgumentCaptor.forClass(Task.class);verify(repository).save(captor.capture());
  assertEquals(TaskPriority.HIGH,captor.getValue().getPriority());assertEquals(TaskPriority.HIGH,result.priority());}
 @Test void shouldChangePriorityWhenUpdatingTask(){
  // Arrange
  Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));
  // Act
  var result=service.update(1L,new TaskRequest("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.HIGH));
  // Assert
  assertEquals(TaskPriority.HIGH,result.priority());assertEquals(TaskPriority.HIGH,task.getPriority());}
 @Test void shouldFilterByTitleAndStatusWhenBothAreInformed(){
  // Arrange
  Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);when(repository.findByTitleContainingIgnoreCaseAndStatus("copilot",TaskStatus.PENDING)).thenReturn(List.of(task));
  // Act
  var result=service.findAll("copilot",TaskStatus.PENDING);
  // Assert
  assertEquals(1,result.size());assertEquals("Estudar Copilot",result.get(0).title());verify(repository,never()).findAll();}
 @Test void shouldFilterOnlyByTitleWhenStatusIsNotInformed(){
  // Arrange
  Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.DONE,TaskPriority.LOW);when(repository.findByTitleContainingIgnoreCase("COPILOT")).thenReturn(List.of(task));
  // Act
  var result=service.findAll("COPILOT",null);
  // Assert
  assertEquals(1,result.size());assertEquals(TaskStatus.DONE,result.get(0).status());verify(repository).findByTitleContainingIgnoreCase("COPILOT");}
 @Test void shouldFilterOnlyByStatusWhenTitleIsBlank(){
  // Arrange
  Task task=new Task("Revisar código","Descrição",TaskStatus.IN_PROGRESS,TaskPriority.MEDIUM);when(repository.findByStatus(TaskStatus.IN_PROGRESS)).thenReturn(List.of(task));
  // Act
  var result=service.findAll("   ",TaskStatus.IN_PROGRESS);
  // Assert
  assertEquals(1,result.size());assertEquals(TaskStatus.IN_PROGRESS,result.get(0).status());verify(repository,never()).findByTitleContainingIgnoreCaseAndStatus(any(),any());}
 @Test void shouldReturnAllTasksWhenNoFilterIsInformed(){
  // Arrange
  when(repository.findAll()).thenReturn(List.of(new Task("Tarefa um","",TaskStatus.PENDING,TaskPriority.LOW),new Task("Tarefa dois","",TaskStatus.DONE,TaskPriority.HIGH)));
  // Act
  var result=service.findAll(null,null);
  // Assert
  assertEquals(2,result.size());verify(repository).findAll();}
 @Test void shouldTrimTitleBeforeSearching(){
  // Arrange
  when(repository.findByTitleContainingIgnoreCase("copilot")).thenReturn(List.of());
  // Act
  var result=service.findAll("  copilot  ",null);
  // Assert
  assertTrue(result.isEmpty());verify(repository).findByTitleContainingIgnoreCase("copilot");}
}
