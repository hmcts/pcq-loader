package uk.gov.hmcts.reform.pcqloader;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@ExtendWith(OutputCaptureExtension.class)
class PcqLoaderApplicationTest {

    private PcqLoaderApplication testPcqLoaderApplication;

    @Mock
    private PcqLoaderComponent pcqLoaderComponent;

    private static final int TEST_WAIT_PERIOD = 10_000;

    @BeforeEach
    void setUp() {
        testPcqLoaderApplication = new PcqLoaderApplication(
            pcqLoaderComponent
        );
    }

    @Test
    void testApplicationExecuted() throws Exception {
        testPcqLoaderApplication.run(null);
        verify(pcqLoaderComponent, times(1)).execute();
    }

    @Test
    void testApplicationError() {
        assertThrows(Exception.class, () -> {
            doThrow(new Exception()).when(pcqLoaderComponent).execute();
            testPcqLoaderApplication.run(null);
        });
    }

    @Test
    void shouldCatchExceptionAndLogError(CapturedOutput output) throws Exception {

        // given
        doThrow(new IllegalArgumentException("Exception from PCQ Disposer service"))
            .when(pcqLoaderComponent).execute();

        // when
        testPcqLoaderApplication.run(null);

        // then
        verify(pcqLoaderComponent, times(1)).execute();
        assertThat(output).contains("Error executing Pcq Loader");

    }

}
