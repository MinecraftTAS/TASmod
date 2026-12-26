package com.minecrafttas.mctcommon.test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;

import com.minecrafttas.mctcommon.MCTCommon;
import com.minecrafttas.mctcommon.events.EventClient.EventClientInit;
import com.minecrafttas.mctcommon.events.EventListenerRegistry;
import com.minecrafttas.mctcommon.registry.AbstractRegistry;
import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.util.Component;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.TextFormatting;

public class TestRunner extends AbstractRegistry<TestBase> implements EventClientInit {

	private Thread testRunnerThread;
	private Map<String, Map<String, Pair<String, String>>> testResults = new HashMap<>();

	public TestRunner() {
		super("TEST_RUNNER", new LinkedHashMap<>());
	}

	public void register(String testName) {
		try {
			Class<?> testMotion = Class.forName("com.minecrafttas.tasmod.test." + testName);
			register((TestBase) testMotion.newInstance());
		} catch (Exception e) {
			MCTCommon.LOGGER.catching(e);
		}
	}

	@Override
	public void register(TestBase registryObject) {
		EventListenerRegistry.register(registryObject);
		super.register(registryObject);
	}

	@Override
	public void onClientInit(Minecraft mc) {
		if (isTestingEnabled()) {
			testRunnerThread = new Thread(() -> {
				runTests();
			}, "TestRunner");
			testRunnerThread.start();
		}
	}

	private void runTests() {
		MCTCommon.LOGGER.info(MCTCommon.Test, "Running Tests");
		Collection<TestBase> testClasses = this.REGISTRY.values();

		/*
		 * Check if a Favored Annotation is present and only run these classes.
		 * If not, then run all classes
		 */
		List<TestBase> favouredClassCollection = new ArrayList<>();
		for (TestBase testClass : testClasses) {
			if (testClass.getClass().isAnnotationPresent(Favoured.class))
				favouredClassCollection.add(testClass);
		}

		testClasses = favouredClassCollection.isEmpty() ? testClasses : favouredClassCollection;

		/*
		 * Check if a Favored Annotation is present on the methods
		 */
		for (TestBase testClass : testClasses) {

			Method[] methods = testClass.getClass().getMethods();

			List<Method> methodCollection = new ArrayList<>();
			List<Method> favouredMethodCollection = new ArrayList<>();
			for (Method testMethod : methods) {
				if (testMethod.isAnnotationPresent(Test.class)) {

					/*
					 * Apply test order
					 */
					Test testAnnotation = testMethod.getAnnotation(Test.class);
					int insertIndex = testAnnotation.order();

					insertMethod(methodCollection, testMethod, insertIndex);

					if (testMethod.isAnnotationPresent(Favoured.class)) {
						insertMethod(favouredMethodCollection, testMethod, insertIndex);
					}
				}
			}

			List<Method> methodsToRun = favouredMethodCollection.isEmpty() ? methodCollection : favouredMethodCollection;

			/*
			 * Run the tests
			 */
			testClass.beforeAll();
			for (Method testMethod : methodsToRun) {
				String testClassName = testClass.getClass().getSimpleName();
				String testName = testMethod.getName();
				String testDescription = testMethod.getAnnotation(Test.class).value();
				try {
					Minecraft mc = Minecraft.getMinecraft();
					mc.addScheduledTask(() -> {
						mc.ingameGUI.getChatGUI().clearChatMessages(true);
						mc.ingameGUI.addChatMessage(ChatType.CHAT, Component.translatable("Running test %s/%s", Component.literal(testClassName).withStyle(TextFormatting.AQUA), Component.literal(testName).withStyle(TextFormatting.AQUA)).build());
						mc.ingameGUI.addChatMessage(ChatType.CHAT, Component.literal(testDescription).withStyle(TextFormatting.GOLD).build());
						mc.ingameGUI.addChatMessage(ChatType.CHAT, Component.literal("").build());
					});
					testClass.beforeEach();
					testMethod.invoke(testClass);
					TASmod.LOGGER.info("Test {} PASSED", testName);
					mc.addScheduledTask(() -> {
						mc.ingameGUI.addChatMessage(ChatType.CHAT, Component.translatable("Test %s", Component.literal("PASSED").withStyle(TextFormatting.GREEN)).build());
					});

					Map<String, Pair<String, String>> results = testResults.getOrDefault(testClassName, new HashMap<>());
					results.put(testName, Pair.of(testDescription, "PASSED"));
					testResults.put(testClassName, results);

				} catch (Exception e) {
					TASmod.LOGGER.error("Test {} FAILED", testName);
					Map<String, Pair<String, String>> results = testResults.getOrDefault(testClassName, new HashMap<>());
					results.put(testName, Pair.of(testDescription, "FAILED"));
					testResults.put(testClassName, results);

					if (testDescription != null)
						TASmod.LOGGER.error(testDescription);
					TASmod.LOGGER.catching(e.getCause());
					Minecraft mc = Minecraft.getMinecraft();
					mc.addScheduledTask(() -> {
						mc.ingameGUI.addChatMessage(ChatType.CHAT, Component.translatable("Test %s", Component.literal("FAILED").withStyle(TextFormatting.RED)).build());
					});
				} finally {
					testClass.afterEach();
				}
				try {
					Thread.sleep(750);
				} catch (InterruptedException e) {
					TASmod.LOGGER.catching(e);
				}
			}
			testClass.afterAll();
		}
		testResults.forEach((testClass, tests) -> {
			TASmod.LOGGER.info("=========== {}", testClass);
			tests.forEach((testName, testResult) -> {
				if (testResult.getRight().equals("FAILED"))
					TASmod.LOGGER.error("\t{} {} ({})", testName, testResult.getRight(), testResult.getLeft());
				else
					TASmod.LOGGER.info("\t{} {}", testName, testResult.getRight());
			});
		});
		System.exit(0);
	}

	private void insertMethod(List<Method> methodCollection, Method testMethod, int insertIndex) {
		if (insertIndex == -1 || methodCollection.size() <= insertIndex)
			methodCollection.add(testMethod);
		else
			methodCollection.add(insertIndex, testMethod);
	}

	public static boolean isTestingEnabled() {
		return System.getProperty("mctcommon.testrunner", "false").equals("true");
	}
}
