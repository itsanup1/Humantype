import { HumanTypeCard } from '../../components/HumanTypeCard';
import { Strings } from '../../strings';

/**
 * Shows the keyboard's enablement status. In Stage 1 there is no keyboard, so the
 * status is always "Not enabled yet".
 */
export function KeyboardStatusCard() {
  return (
    <HumanTypeCard>
      <div className="p-4 flex items-center gap-4">
        <span
          aria-hidden="true"
          className="shrink-0 w-3 h-3 rounded-full bg-outline"
        />
        <div className="flex flex-col gap-0.5 min-w-0">
          <span className="text-sm leading-5 font-medium text-on-surface-variant">
            {Strings.homeStatusTitle}
          </span>
          <span className="text-base leading-6 font-semibold text-on-surface">
            {Strings.homeStatusValue}
          </span>
          <span className="text-sm leading-5 text-on-surface-variant">
            {Strings.homeStatusDetail}
          </span>
        </div>
      </div>
    </HumanTypeCard>
  );
}
