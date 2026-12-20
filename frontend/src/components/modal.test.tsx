import { expect, mock, test } from "bun:test";
import { fireEvent, render } from "@testing-library/react";
import { Modal } from "./modal";

test("backdrop closing is opt-in", () => {
  const defaultClose = mock(() => undefined);
  const optInClose = mock(() => undefined);
  const { container, rerender } = render(
    <Modal title="Default" closeLabel="Close" onClose={defaultClose}>
      <p>content</p>
    </Modal>,
  );
  const backdrop = container.querySelector<HTMLElement>(".modal-backdrop");
  if (backdrop === null) throw new Error("Missing modal backdrop");

  fireEvent.click(backdrop);
  expect(defaultClose).not.toHaveBeenCalled();

  rerender(
    <Modal title="Opt in" closeLabel="Close" onClose={optInClose} closeOnBackdropClick>
      <p>content</p>
    </Modal>,
  );
  fireEvent.click(backdrop);
  expect(optInClose).toHaveBeenCalledTimes(1);
});
