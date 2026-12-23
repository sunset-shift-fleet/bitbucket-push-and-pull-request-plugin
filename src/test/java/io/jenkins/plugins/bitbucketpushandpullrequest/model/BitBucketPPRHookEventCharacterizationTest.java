package io.jenkins.plugins.bitbucketpushandpullrequest.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.naming.OperationNotSupportedException;

import org.junit.jupiter.api.Test;

import io.jenkins.plugins.bitbucketpushandpullrequest.model.cloud.BitBucketPPRActor;
import io.jenkins.plugins.bitbucketpushandpullrequest.model.server.BitBucketPPRServerActor;

class BitBucketPPRHookEventCharacterizationTest {

  @Test
  void reviewerKeyUsesThirdPart() throws Exception {
    BitBucketPPRHookEvent e = new BitBucketPPRHookEvent("pr:reviewer:approved");
    assertEquals("pr", e.getEvent());
    assertEquals("approved", e.getAction());
    assertEquals("pr:reviewer:approved", e.getBitbucketEventKey());
  }

  @Test
  void commentKeyJoinsSecondAndThirdPart() throws Exception {
    BitBucketPPRHookEvent e = new BitBucketPPRHookEvent("pr:comment:added");
    assertEquals("comment:added", e.getAction());
  }

  @Test
  void pingIsSupported() throws Exception {
    BitBucketPPRHookEvent e = new BitBucketPPRHookEvent("diagnostics:ping");
    assertEquals("ping", e.getAction());
    assertEquals(
        "BitBucketPPREvent [bitbucketEventKey = diagnostics:ping, event = diagnostics, action = ping]",
        e.toString());
  }

  // Looks like a bug (BitBucketPPRHookEvent.checkOperationSupported): operator precedence makes
  // the cloud "pullrequest" event accepted for any action.
  @Test
  void cloudPullRequestEventAcceptsAnyAction() throws Exception {
    assertEquals("whatever", new BitBucketPPRHookEvent("pullrequest:whatever").getAction());
  }

  @Test
  void serverPrWithUnknownActionRejected() {
    OperationNotSupportedException e = assertThrows(OperationNotSupportedException.class,
        () -> new BitBucketPPRHookEvent("pr:bogus"));
    assertEquals("The event action pr : bogus with bitbucket Event Key pr:bogus is not supported.",
        e.getMessage());
  }

  @Test
  void keyWithoutColonThrowsArrayIndex() {
    assertThrows(ArrayIndexOutOfBoundsException.class, () -> new BitBucketPPRHookEvent("repo"));
  }

  @Test
  void cloudActorAccessors() {
    BitBucketPPRActor a = new BitBucketPPRActor();
    assertNull(a.getDisplayName());
    a.setDisplayName("d");
    a.setAccountId("acc");
    a.setType("user");
    a.setNickname("nick");
    a.setUuid("u");
    assertEquals("d", a.getDisplayName());
    assertEquals("acc", a.getAccountId());
    assertEquals("user", a.getType());
    assertEquals("nick", a.getNickname());
    assertEquals("u", a.getUuid());
  }

  @Test
  void serverActorAccessors() {
    BitBucketPPRServerActor a = new BitBucketPPRServerActor();
    a.setName("n");
    a.setEmailAddress("e@x");
    a.setId("1");
    a.setDisplayName("d");
    a.setActive(true);
    a.setSlug("s");
    a.setType("NORMAL");
    assertEquals("n", a.getName());
    assertEquals("e@x", a.getEmailAddress());
    assertEquals("1", a.getId());
    assertEquals("d", a.getDisplayName());
    assertTrue(a.isActive());
    assertEquals("s", a.getSlug());
    assertEquals("NORMAL", a.getType());
    assertNull(a.getLinks());
  }
}
